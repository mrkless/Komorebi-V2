package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.BillFrequency
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.Category
import com.example.data.model.LedgerTransaction
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.domain.PayCycleCalculator
import kotlinx.coroutines.flow.Flow

data class GoalSplitAllocation(
  val goalId: Long,
  val amountCentavos: Long,
)

class LedgerRepository(private val database: AppDatabase) {
  private val cardDao = database.bankCardDao()
  private val categoryDao = database.categoryDao()
  private val txDao = database.ledgerTransactionDao()
  private val goalDao = database.savingsGoalDao()
  private val recurringDao = database.recurringRuleDao()
  private val billDao = database.billDao()

  val activeCards: Flow<List<BankCard>> = cardDao.observeActiveCards()
  val allCards: Flow<List<BankCard>> = cardDao.observeAllCards()
  val categories: Flow<List<Category>> = categoryDao.observeAllCategories()
  val transactions: Flow<List<LedgerTransaction>> = txDao.observeAllTransactions()
  val savingsGoals: Flow<List<SavingsGoal>> = goalDao.observeAllGoals()
  val recurringRules: Flow<List<RecurringRule>> = recurringDao.observeAllRules()
  val bills: Flow<List<Bill>> = billDao.observeAllBills()

  suspend fun ensureDefaultCategoriesSeeded() {
    if (categoryDao.count() == 0) {
      categoryDao.insertAll(AppDatabase.defaultEmployeeCategories())
      if (cardDao.observeAllCards().let { true }) {
        // Seed a ready-to-use Cash on Hand wallet on first launch
        cardDao.insert(AppDatabase.defaultCashWallet())
      }
    }
  }

  suspend fun saveBankCard(card: BankCard): Long {
    return if (card.id == 0L) {
      cardDao.insert(card)
    } else {
      cardDao.update(card)
      card.id
    }
  }

  suspend fun archiveCard(cardId: Long) {
    val existing = cardDao.getById(cardId) ?: return
    cardDao.update(existing.copy(isArchived = true))
  }

  suspend fun saveCategory(category: Category): Long {
    return if (category.id == 0L) {
      categoryDao.insert(category)
    } else {
      categoryDao.update(category)
      category.id
    }
  }

  suspend fun deleteCategory(categoryId: Long) {
    categoryDao.deleteById(categoryId)
  }

  suspend fun recordDeposit(
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    isPaycheck: Boolean,
    timestampMillis: Long,
    goalSplits: List<GoalSplitAllocation> = emptyList(),
    deductSplitsFromCard: Boolean = true,
  ) {
    if (amountCentavos <= 0L) return
    database.withTransaction {
      cardDao.adjustBalance(cardId, amountCentavos)
      txDao.insert(
        LedgerTransaction(
          type = TransactionType.INCOME,
          amountCentavos = amountCentavos,
          cardId = cardId,
          categoryId = categoryId,
          note = note.trim(),
          timestampMillis = timestampMillis,
          isPaycheck = isPaycheck,
        )
      )
      for (split in goalSplits) {
        if (split.amountCentavos <= 0L) continue
        val goal = goalDao.getById(split.goalId) ?: continue
        if (deductSplitsFromCard) {
          cardDao.adjustBalance(cardId, -split.amountCentavos)
        }
        val newSaved = goal.currentSavedCentavos + split.amountCentavos
        goalDao.update(
          goal.copy(
            currentSavedCentavos = newSaved,
            isCompleted = newSaved >= goal.targetAmountCentavos,
          )
        )
        txDao.insert(
          LedgerTransaction(
            type = TransactionType.GOAL_CONTRIBUTION,
            amountCentavos = split.amountCentavos,
            cardId = cardId,
            goalId = goal.id,
            note = if (note.isBlank()) "Payday split to ${goal.name}" else "$note · ${goal.name}",
            timestampMillis = timestampMillis,
            isPaycheck = isPaycheck,
          )
        )
      }
    }
  }

  suspend fun recordExpense(
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    timestampMillis: Long,
  ) {
    if (amountCentavos <= 0L) return
    database.withTransaction {
      cardDao.adjustBalance(cardId, -amountCentavos)
      txDao.insert(
        LedgerTransaction(
          type = TransactionType.EXPENSE,
          amountCentavos = amountCentavos,
          cardId = cardId,
          categoryId = categoryId,
          note = note.trim(),
          timestampMillis = timestampMillis,
        )
      )
    }
  }

  suspend fun recordTransfer(
    fromCardId: Long,
    toCardId: Long,
    amountCentavos: Long,
    note: String,
    timestampMillis: Long,
  ) {
    if (amountCentavos <= 0L || fromCardId == toCardId) return
    database.withTransaction {
      cardDao.adjustBalance(fromCardId, -amountCentavos)
      cardDao.adjustBalance(toCardId, amountCentavos)
      txDao.insert(
        LedgerTransaction(
          type = TransactionType.TRANSFER,
          amountCentavos = amountCentavos,
          cardId = fromCardId,
          toCardId = toCardId,
          note = note.trim(),
          timestampMillis = timestampMillis,
        )
      )
    }
  }

  suspend fun updateTransaction(updated: LedgerTransaction) {
    if (updated.amountCentavos <= 0L) return
    database.withTransaction {
      val previous = txDao.getById(updated.id) ?: return@withTransaction
      reverseBalanceAndGoalImpact(previous)
      applyBalanceAndGoalImpact(updated)
      txDao.update(updated)
    }
  }

  suspend fun deleteTransaction(transactionId: Long): LedgerTransaction? {
    return database.withTransaction {
      val existing = txDao.getById(transactionId) ?: return@withTransaction null
      reverseBalanceAndGoalImpact(existing)
      txDao.deleteById(transactionId)
      existing
    }
  }

  suspend fun restoreTransaction(transaction: LedgerTransaction) {
    database.withTransaction {
      applyBalanceAndGoalImpact(transaction)
      txDao.insert(transaction)
    }
  }

  private suspend fun reverseBalanceAndGoalImpact(tx: LedgerTransaction) {
    when (tx.type) {
      TransactionType.INCOME -> {
        cardDao.adjustBalance(tx.cardId, -tx.amountCentavos)
        tx.goalId?.let { goalId ->
          goalDao.getById(goalId)?.let { goal ->
            val restored = goal.currentSavedCentavos + tx.amountCentavos
            goalDao.update(
              goal.copy(
                currentSavedCentavos = restored,
                isCompleted = restored >= goal.targetAmountCentavos,
              )
            )
          }
        }
      }
      TransactionType.EXPENSE -> cardDao.adjustBalance(tx.cardId, tx.amountCentavos)
      TransactionType.TRANSFER -> {
        cardDao.adjustBalance(tx.cardId, tx.amountCentavos)
        tx.toCardId?.let { cardDao.adjustBalance(it, -tx.amountCentavos) }
      }
      TransactionType.GOAL_CONTRIBUTION -> {
        cardDao.adjustBalance(tx.cardId, tx.amountCentavos)
        tx.goalId?.let { goalId ->
          goalDao.getById(goalId)?.let { goal ->
            val reverted = (goal.currentSavedCentavos - tx.amountCentavos).coerceAtLeast(0L)
            goalDao.update(
              goal.copy(
                currentSavedCentavos = reverted,
                isCompleted = reverted >= goal.targetAmountCentavos,
              )
            )
          }
        }
      }
    }
  }

  private suspend fun applyBalanceAndGoalImpact(tx: LedgerTransaction) {
    when (tx.type) {
      TransactionType.INCOME -> {
        cardDao.adjustBalance(tx.cardId, tx.amountCentavos)
        tx.goalId?.let { goalId ->
          goalDao.getById(goalId)?.let { goal ->
            val updatedSaved = (goal.currentSavedCentavos - tx.amountCentavos).coerceAtLeast(0L)
            goalDao.update(
              goal.copy(
                currentSavedCentavos = updatedSaved,
                isCompleted = updatedSaved >= goal.targetAmountCentavos,
              )
            )
          }
        }
      }
      TransactionType.EXPENSE -> cardDao.adjustBalance(tx.cardId, -tx.amountCentavos)
      TransactionType.TRANSFER -> {
        cardDao.adjustBalance(tx.cardId, -tx.amountCentavos)
        tx.toCardId?.let { cardDao.adjustBalance(it, tx.amountCentavos) }
      }
      TransactionType.GOAL_CONTRIBUTION -> {
        cardDao.adjustBalance(tx.cardId, -tx.amountCentavos)
        tx.goalId?.let { goalId ->
          goalDao.getById(goalId)?.let { goal ->
            val updatedSaved = goal.currentSavedCentavos + tx.amountCentavos
            goalDao.update(
              goal.copy(
                currentSavedCentavos = updatedSaved,
                isCompleted = updatedSaved >= goal.targetAmountCentavos,
              )
            )
          }
        }
      }
    }
  }

  suspend fun saveGoal(goal: SavingsGoal): Long {
    val normalized =
      goal.copy(isCompleted = goal.currentSavedCentavos >= goal.targetAmountCentavos)
    return if (normalized.id == 0L) {
      goalDao.insert(normalized)
    } else {
      goalDao.update(normalized)
      normalized.id
    }
  }

  suspend fun deleteGoal(goalId: Long) {
    goalDao.deleteById(goalId)
  }

  suspend fun contributeToGoal(
    goalId: Long,
    cardId: Long,
    amountCentavos: Long,
    note: String,
    timestampMillis: Long = System.currentTimeMillis(),
  ): Boolean {
    if (amountCentavos <= 0L) return false
    var contributed = false
    database.withTransaction {
      val goal = goalDao.getById(goalId) ?: return@withTransaction
      val card = cardDao.getById(cardId) ?: return@withTransaction
      if (card.balanceCentavos < amountCentavos) {
        return@withTransaction
      }
      cardDao.adjustBalance(cardId, -amountCentavos)
      val newSaved = goal.currentSavedCentavos + amountCentavos
      goalDao.update(
        goal.copy(
          currentSavedCentavos = newSaved,
          isCompleted = newSaved >= goal.targetAmountCentavos,
        )
      )
      txDao.insert(
        LedgerTransaction(
          type = TransactionType.GOAL_CONTRIBUTION,
          amountCentavos = amountCentavos,
          cardId = cardId,
          goalId = goalId,
          note = note.ifBlank { "Saved for ${goal.name}" },
          timestampMillis = timestampMillis,
        )
      )
      contributed = true
    }
    return contributed
  }

  suspend fun withdrawFromGoal(
    goalId: Long,
    cardId: Long,
    amountCentavos: Long,
    note: String,
    timestampMillis: Long = System.currentTimeMillis(),
  ): Long {
    if (amountCentavos <= 0L) return 0L
    var withdrawn = 0L
    database.withTransaction {
      val goal = goalDao.getById(goalId) ?: return@withTransaction
      val actual = amountCentavos.coerceAtMost(goal.currentSavedCentavos)
      if (actual <= 0L) return@withTransaction
      withdrawn = actual
      cardDao.adjustBalance(cardId, actual)
      val newSaved = (goal.currentSavedCentavos - actual).coerceAtLeast(0L)
      goalDao.update(
        goal.copy(
          currentSavedCentavos = newSaved,
          isCompleted = newSaved >= goal.targetAmountCentavos,
        )
      )
      txDao.insert(
        LedgerTransaction(
          type = TransactionType.INCOME,
          amountCentavos = actual,
          cardId = cardId,
          goalId = goalId,
          note = note.ifBlank { "Used from ${goal.name}" },
          timestampMillis = timestampMillis,
        )
      )
    }
    return withdrawn
  }

  suspend fun saveRecurringRule(rule: RecurringRule): Long {
    return if (rule.id == 0L) {
      recurringDao.insert(rule)
    } else {
      recurringDao.update(rule)
      rule.id
    }
  }

  suspend fun toggleRecurringRuleActive(ruleId: Long) {
    val rule = recurringDao.getById(ruleId) ?: return
    recurringDao.update(rule.copy(isActive = !rule.isActive))
  }

  suspend fun deleteRecurringRule(ruleId: Long) {
    recurringDao.deleteById(ruleId)
  }

  suspend fun processAutoPostRecurringRules(nowMillis: Long = System.currentTimeMillis()): Int {
    val endOfToday = PayCycleCalculator.endOfDay(nowMillis)
    val dueRules = recurringDao.getDueActiveRules(endOfToday).filter { it.autoPost }
    var postedCount = 0
    for (rule in dueRules) {
      var cursorDue = rule.nextDueDateMillis
      var guard = 0
      while (cursorDue <= endOfToday && guard < 24) {
        postSingleRecurringInstance(rule, cursorDue)
        cursorDue =
          PayCycleCalculator.advanceRecurringDueDate(
            currentDueMillis = cursorDue,
            frequency = rule.frequency,
            dayPrimary = rule.dayOfMonthPrimary,
            daySecondary = rule.dayOfMonthSecondary,
            isEndOfMonthSecondary = rule.isEndOfMonthSecondary,
          )
        postedCount++
        guard++
      }
      recurringDao.update(rule.copy(nextDueDateMillis = cursorDue))
    }
    return postedCount
  }

  suspend fun postRecurringRuleNow(ruleId: Long) {
    val rule = recurringDao.getById(ruleId) ?: return
    database.withTransaction {
      postSingleRecurringInstance(rule, System.currentTimeMillis())
      val nextDue =
        PayCycleCalculator.advanceRecurringDueDate(
          currentDueMillis = rule.nextDueDateMillis,
          frequency = rule.frequency,
          dayPrimary = rule.dayOfMonthPrimary,
          daySecondary = rule.dayOfMonthSecondary,
          isEndOfMonthSecondary = rule.isEndOfMonthSecondary,
        )
      recurringDao.update(rule.copy(nextDueDateMillis = nextDue))
    }
  }

  suspend fun skipRecurringRuleCycle(ruleId: Long) {
    val rule = recurringDao.getById(ruleId) ?: return
    val nextDue =
      PayCycleCalculator.advanceRecurringDueDate(
        currentDueMillis = rule.nextDueDateMillis,
        frequency = rule.frequency,
        dayPrimary = rule.dayOfMonthPrimary,
        daySecondary = rule.dayOfMonthSecondary,
        isEndOfMonthSecondary = rule.isEndOfMonthSecondary,
      )
    recurringDao.update(rule.copy(nextDueDateMillis = nextDue))
  }

  private suspend fun postSingleRecurringInstance(rule: RecurringRule, timestampMillis: Long) {
    val delta =
      if (rule.type == TransactionType.INCOME) rule.amountCentavos else -rule.amountCentavos
    database.withTransaction {
      cardDao.adjustBalance(rule.cardId, delta)
      txDao.insert(
        LedgerTransaction(
          type = rule.type,
          amountCentavos = rule.amountCentavos,
          cardId = rule.cardId,
          categoryId = rule.categoryId,
          note = rule.title,
          timestampMillis = timestampMillis,
          recurringRuleId = rule.id,
          isPaycheck = rule.type == TransactionType.INCOME,
        )
      )
    }
  }

  suspend fun saveBill(bill: Bill): Long {
    return if (bill.id == 0L) {
      billDao.insert(bill)
    } else {
      billDao.update(bill)
      bill.id
    }
  }

  suspend fun deleteBill(billId: Long) {
    billDao.deleteById(billId)
  }

  suspend fun toggleBillPaused(billId: Long) {
    val bill = billDao.getById(billId) ?: return
    val nextStatus =
      when (bill.status) {
        BillStatus.UPCOMING -> BillStatus.PAUSED
        BillStatus.PAUSED -> BillStatus.UPCOMING
        BillStatus.COMPLETED -> BillStatus.UPCOMING
      }
    billDao.update(bill.copy(status = nextStatus))
  }

  suspend fun payBill(
    billId: Long,
    cardId: Long,
    actualAmountCentavos: Long,
    paidAtMillis: Long = System.currentTimeMillis(),
    note: String = "",
  ): Bill? {
    if (actualAmountCentavos <= 0L) return null
    return database.withTransaction {
      val bill = billDao.getById(billId) ?: return@withTransaction null
      cardDao.adjustBalance(cardId, -actualAmountCentavos)

      val newPaidInstallments =
        if (bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null) {
          (bill.paidInstallments + 1).coerceAtMost(bill.totalInstallments)
        } else {
          bill.paidInstallments
        }

      val isCompleted =
        when {
          bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null ->
            newPaidInstallments >= bill.totalInstallments
          bill.frequency == BillFrequency.ONE_TIME -> true
          else -> false
        }

      val defaultTxNote =
        if (bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null) {
          "${bill.title} ($newPaidInstallments/${bill.totalInstallments})"
        } else {
          bill.title
        }

      txDao.insert(
        LedgerTransaction(
          type = TransactionType.EXPENSE,
          amountCentavos = actualAmountCentavos,
          cardId = cardId,
          categoryId = bill.categoryId,
          billId = bill.id,
          note = note.trim().ifBlank { defaultTxNote },
          timestampMillis = paidAtMillis,
        )
      )

      val nextDue =
        if (isCompleted || bill.frequency == BillFrequency.ONE_TIME) {
          bill.nextDueDateMillis
        } else {
          PayCycleCalculator.advanceBillDueDate(
            currentDueMillis = bill.nextDueDateMillis,
            frequency = bill.frequency,
            dayPrimary = bill.dueDayPrimary,
            daySecondary = bill.dueDaySecondary,
            isEndOfMonthSecondary = bill.isEndOfMonthSecondary,
          )
        }

      val updated =
        bill.copy(
          lastPaidAmountCentavos = actualAmountCentavos,
          lastPaidDateMillis = paidAtMillis,
          paidInstallments = newPaidInstallments,
          nextDueDateMillis = nextDue,
          status = if (isCompleted) BillStatus.COMPLETED else BillStatus.UPCOMING,
        )
      billDao.update(updated)
      updated
    }
  }

  suspend fun skipBillCycle(billId: Long) {
    val bill = billDao.getById(billId) ?: return
    if (bill.frequency == BillFrequency.ONE_TIME) {
      billDao.update(bill.copy(status = BillStatus.COMPLETED))
    } else {
      val nextDue =
        PayCycleCalculator.advanceBillDueDate(
          currentDueMillis = bill.nextDueDateMillis,
          frequency = bill.frequency,
          dayPrimary = bill.dueDayPrimary,
          daySecondary = bill.dueDaySecondary,
          isEndOfMonthSecondary = bill.isEndOfMonthSecondary,
        )
      billDao.update(bill.copy(nextDueDateMillis = nextDue))
    }
  }

  suspend fun clearLedgerRecords() {
    database.withTransaction {
      txDao.deleteAll()
      cardDao.resetAllBalances()
      goalDao.resetAllProgress()
    }
  }

  suspend fun resetAllSanctuaryData() {
    database.withTransaction {
      txDao.deleteAll()
      recurringDao.deleteAll()
      billDao.deleteAll()
      goalDao.deleteAll()
      cardDao.deleteAll()
      categoryDao.deleteAll()
      categoryDao.insertAll(AppDatabase.defaultEmployeeCategories())
      cardDao.insert(AppDatabase.defaultCashWallet())
    }
  }
}
