package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.BillFrequency
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.CardType
import com.example.data.model.RecurringFrequency
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.repository.GoalSplitAllocation
import com.example.data.repository.LedgerRepository
import com.example.domain.PayCycleCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {
  private lateinit var db: AppDatabase
  private lateinit var repo: LedgerRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repo = LedgerRepository(db)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches Komorebi Budget`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Komorebi Budget", context.getString(R.string.app_name))
  }

  @Test
  fun `deposit 5000 to BDO card with goal split updates card and goal atomically`() = runBlocking {
    repo.ensureDefaultCategoriesSeeded()
    val bdoId =
      repo.saveBankCard(
        BankCard(name = "BDO Payroll", bankLabel = "BDO", cardType = CardType.PAYROLL, balanceCentavos = 0L)
      )
    val goalId =
      repo.saveGoal(
        SavingsGoal(name = "Emergency Fund", targetAmountCentavos = 5000000L, currentSavedCentavos = 0L)
      )

    repo.recordDeposit(
      cardId = bdoId,
      amountCentavos = 500000L, // ₱5,000.00
      categoryId = null,
      note = "Payday",
      isPaycheck = true,
      timestampMillis = System.currentTimeMillis(),
      goalSplits = listOf(GoalSplitAllocation(goalId = goalId, amountCentavos = 100000L)),
      deductSplitsFromCard = true,
    )

    val card = repo.activeCards.first().first { it.id == bdoId }
    val goal = repo.savingsGoals.first().first { it.id == goalId }
    assertEquals(400000L, card.balanceCentavos) // ₱4,000.00 left spendable on BDO
    assertEquals(100000L, goal.currentSavedCentavos) // ₱1,000.00 in Emergency Fund
  }

  @Test
  fun `auto post recurring bill deducts card balance and advances due date`() = runBlocking {
    val bdoId =
      repo.saveBankCard(
        BankCard(name = "BDO", bankLabel = "BDO", cardType = CardType.DEBIT, balanceCentavos = 500000L)
      )
    val now = System.currentTimeMillis()
    repo.saveRecurringRule(
      RecurringRule(
        title = "Fiber Internet",
        type = TransactionType.EXPENSE,
        amountCentavos = 150000L,
        cardId = bdoId,
        categoryId = null,
        frequency = RecurringFrequency.MONTHLY,
        dayOfMonthPrimary = 15,
        nextDueDateMillis = now - 1000L,
        autoPost = true,
      )
    )

    val posted = repo.processAutoPostRecurringRules(now)
    assertEquals(1, posted)
    val card = repo.activeCards.first().first { it.id == bdoId }
    assertEquals(350000L, card.balanceCentavos)
  }

  @Test
  fun `withdraw from goal moves funds back to card and delete undo restores balance`() = runBlocking {
    val cardId =
      repo.saveBankCard(
        BankCard(name = "Maya", bankLabel = "Maya", cardType = CardType.EWALLET, balanceCentavos = 100000L)
      )
    val goalId =
      repo.saveGoal(
        SavingsGoal(name = "Travel", targetAmountCentavos = 500000L, currentSavedCentavos = 250000L)
      )

    val withdrawn = repo.withdrawFromGoal(goalId, cardId, 100000L, "Ticket")
    assertEquals(100000L, withdrawn)
    assertEquals(200000L, repo.activeCards.first().first { it.id == cardId }.balanceCentavos)
    assertEquals(150000L, repo.savingsGoals.first().first { it.id == goalId }.currentSavedCentavos)

    val txId = repo.transactions.first().first().id
    val deleted = repo.deleteTransaction(txId)!!
    assertEquals(100000L, repo.activeCards.first().first { it.id == cardId }.balanceCentavos)
    assertEquals(250000L, repo.savingsGoals.first().first { it.id == goalId }.currentSavedCentavos)

    repo.restoreTransaction(deleted)
    assertEquals(200000L, repo.activeCards.first().first { it.id == cardId }.balanceCentavos)
    assertEquals(150000L, repo.savingsGoals.first().first { it.id == goalId }.currentSavedCentavos)
  }

  @Test
  fun `paying variable utility bill deducts actual amount, links transaction, and advances due date`() = runBlocking {
    val cardId =
      repo.saveBankCard(
        BankCard(name = "GCash", bankLabel = "GCash", cardType = CardType.EWALLET, balanceCentavos = 1000000L)
      )
    val dueMillis = PayCycleCalculator.startOfDay(System.currentTimeMillis())
    val billId =
      repo.saveBill(
        Bill(
          title = "Meralco",
          kind = BillKind.UTILITY,
          amountCentavos = 300000L,
          isVariableAmount = true,
          frequency = BillFrequency.MONTHLY,
          dueDayPrimary = 15,
          nextDueDateMillis = dueMillis,
          cardId = cardId,
        )
      )

    val paidBill = repo.payBill(billId, cardId, actualAmountCentavos = 345000L)!!
    assertEquals(655000L, repo.activeCards.first().first { it.id == cardId }.balanceCentavos)
    assertEquals(345000L, paidBill.lastPaidAmountCentavos)
    assertEquals(BillStatus.UPCOMING, paidBill.status)
    assertEquals(true, paidBill.nextDueDateMillis > dueMillis)

    val linkedTx = repo.transactions.first().first { it.billId == billId }
    assertEquals(345000L, linkedTx.amountCentavos)
    assertEquals(TransactionType.EXPENSE, linkedTx.type)
  }

  @Test
  fun `paying installment bill increments progress and completes on final term`() = runBlocking {
    val cardId =
      repo.saveBankCard(
        BankCard(name = "BPI Credit", bankLabel = "BPI", cardType = CardType.CREDIT, balanceCentavos = 500000L)
      )
    val billId =
      repo.saveBill(
        Bill(
          title = "Phone Plan",
          kind = BillKind.INSTALLMENT,
          amountCentavos = 100000L,
          frequency = BillFrequency.MONTHLY,
          dueDayPrimary = 20,
          nextDueDateMillis = PayCycleCalculator.startOfDay(System.currentTimeMillis()),
          cardId = cardId,
          totalInstallments = 2,
          paidInstallments = 0,
        )
      )

    val afterFirst = repo.payBill(billId, cardId, 100000L)!!
    assertEquals(1, afterFirst.paidInstallments)
    assertEquals(BillStatus.UPCOMING, afterFirst.status)

    val afterSecond = repo.payBill(billId, cardId, 100000L)!!
    assertEquals(2, afterSecond.paidInstallments)
    assertEquals(BillStatus.COMPLETED, afterSecond.status)
    assertEquals(300000L, repo.activeCards.first().first { it.id == cardId }.balanceCentavos)
  }
}
