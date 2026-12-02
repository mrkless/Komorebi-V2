package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.model.AnalyticsPeriod
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.CardType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LedgerTransaction
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.repository.GoalSplitAllocation
import com.example.data.repository.LedgerRepository
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsSnapshot
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.domain.PayCycleConfig
import com.example.domain.PayCycleWindow
import com.example.notifications.BudgetNotificationManager
import com.example.ui.components.PokoMood
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LedgerFilterState(
  val searchQuery: String = "",
  val selectedCardId: Long? = null,
  val selectedCategoryId: Long? = null,
  val selectedType: TransactionType? = null,
)

data class BudgetUiState(
  val isLoading: Boolean = true,
  val cards: List<BankCard> = emptyList(),
  val categories: List<Category> = emptyList(),
  val transactions: List<LedgerTransaction> = emptyList(),
  val filteredTransactions: List<LedgerTransaction> = emptyList(),
  val goals: List<SavingsGoal> = emptyList(),
  val recurringRules: List<RecurringRule> = emptyList(),
  val bills: List<Bill> = emptyList(),
  val urgentBills: List<Bill> = emptyList(),
  val pendingConfirmationRules: List<RecurringRule> = emptyList(),
  val payCycleConfig: PayCycleConfig = PayCycleConfig(),
  val payCycleWindow: PayCycleWindow = PayCycleCalculator.computeCurrentWindow(PayCycleConfig()),
  val totalLiquidBalanceCentavos: Long = 0L,
  val cashBalanceCentavos: Long = 0L,
  val bankCardsBalanceCentavos: Long = 0L,
  val upcomingRecurringExpenseBeforePaydayCentavos: Long = 0L,
  val upcomingBillsBeforePaydayCentavos: Long = 0L,
  val paidBillsThisCycleCentavos: Long = 0L,
  val safeToSpendCentavos: Long = 0L,
  val todayExpenseCentavos: Long = 0L,
  val thisMonthExpenseCentavos: Long = 0L,
  val currentCycleIncomeCentavos: Long = 0L,
  val currentCycleExpenseCentavos: Long = 0L,
  val ledgerFilter: LedgerFilterState = LedgerFilterState(),
  val analyticsPeriod: AnalyticsPeriod = AnalyticsPeriod.CURRENT_PAY_CYCLE,
  val analyticsCardId: Long? = null,
  val analyticsSnapshot: AnalyticsSnapshot =
    AnalyticsEngine.compute(
      transactions = emptyList(),
      categories = emptyList(),
      period = AnalyticsPeriod.CURRENT_PAY_CYCLE,
      selectedCardId = null,
      payCycleWindow = PayCycleCalculator.computeCurrentWindow(PayCycleConfig()),
    ),
)

private data class CoreStreams(
  val cards: List<BankCard>,
  val categories: List<Category>,
  val transactions: List<LedgerTransaction>,
  val goals: List<SavingsGoal>,
  val rules: List<RecurringRule>,
  val bills: List<Bill>,
)

data class KomorebiToastEvent(
  val message: String,
  val isCelebration: Boolean = false,
  val mood: PokoMood = PokoMood.CALM,
  val canUndo: Boolean = false,
)

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val repository = LedgerRepository(database)
  private val preferences = PreferencesRepository(application)

  private val filterState = MutableStateFlow(LedgerFilterState())
  private val analyticsPeriodState = MutableStateFlow(AnalyticsPeriod.CURRENT_PAY_CYCLE)
  private val analyticsCardIdState = MutableStateFlow<Long?>(null)

  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val _toastEvents = MutableSharedFlow<KomorebiToastEvent>(extraBufferCapacity = 8)
  val toastEvents: SharedFlow<KomorebiToastEvent> = _toastEvents.asSharedFlow()

  private var lastDeletedTransaction: LedgerTransaction? = null

  private suspend fun emitToast(
    message: String,
    isCelebration: Boolean = false,
    mood: PokoMood = PokoMood.CALM,
    canUndo: Boolean = false,
  ) {
    _events.emit(message)
    _toastEvents.emit(
      KomorebiToastEvent(
        message = message,
        isCelebration = isCelebration,
        mood = mood,
        canUndo = canUndo,
      )
    )
  }

  private fun tryEmitToast(
    message: String,
    isCelebration: Boolean = false,
    mood: PokoMood = PokoMood.CALM,
    canUndo: Boolean = false,
  ) {
    _events.tryEmit(message)
    _toastEvents.tryEmit(
      KomorebiToastEvent(
        message = message,
        isCelebration = isCelebration,
        mood = mood,
        canUndo = canUndo,
      )
    )
  }

  private val coreStreams =
    combine(
      combine(
        repository.activeCards,
        repository.categories,
        repository.transactions,
      ) { cards, categories, transactions -> Triple(cards, categories, transactions) },
      combine(
        repository.savingsGoals,
        repository.recurringRules,
        repository.bills,
      ) { goals, rules, bills -> Triple(goals, rules, bills) },
    ) { left, right ->
      CoreStreams(
        cards = left.first,
        categories = left.second,
        transactions = left.third,
        goals = right.first,
        rules = right.second,
        bills = right.third,
      )
    }

  val uiState: StateFlow<BudgetUiState> =
    combine(
      coreStreams,
      preferences.payCycleConfig,
      filterState,
      analyticsPeriodState,
      analyticsCardIdState,
    ) { core, config, filter, period, analyticsCardId ->
      val now = System.currentTimeMillis()
      val endOfToday = PayCycleCalculator.endOfDay(now)
      val window = PayCycleCalculator.computeCurrentWindow(config, now)

      val liquidCardsTotal = core.cards.sumOf { it.balanceCentavos }
      val cashTotal =
        core.cards.filter { it.cardType == CardType.CASH }.sumOf { it.balanceCentavos }
      val bankTotal = liquidCardsTotal - cashTotal
      val pendingConfirm =
        core.rules.filter { it.isActive && !it.autoPost && it.nextDueDateMillis <= endOfToday }

      val upcomingRulesBeforePayday =
        core.rules
          .filter {
            it.isActive &&
              it.type == TransactionType.EXPENSE &&
              it.nextDueDateMillis <= window.nextPaydayMillis
          }
          .sumOf { it.amountCentavos }

      val upcomingBillsBeforePayday =
        core.bills
          .filter {
            it.status == BillStatus.UPCOMING &&
              it.nextDueDateMillis <= window.nextPaydayMillis
          }
          .sumOf { it.amountCentavos }

      val upcomingTotalBeforePayday = upcomingRulesBeforePayday + upcomingBillsBeforePayday

      val urgentBills =
        core.bills.filter { bill ->
          if (bill.status != BillStatus.UPCOMING) return@filter false
          val days = PayCycleCalculator.daysUntilDue(bill.nextDueDateMillis, now)
          days <= 7 || bill.nextDueDateMillis <= window.nextPaydayMillis
        }

      val safeToSpend = (liquidCardsTotal - upcomingTotalBeforePayday).coerceAtLeast(0L)

      val startOfToday = PayCycleCalculator.startOfDay(now)
      val monthStart = PayCycleCalculator.monthStart(now)
      val monthEnd = PayCycleCalculator.monthEnd(now)
      val todayExpense =
        core.transactions
          .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in startOfToday..endOfToday }
          .sumOf { it.amountCentavos }
      val thisMonthExpense =
        core.transactions
          .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in monthStart..monthEnd }
          .sumOf { it.amountCentavos }

      val cycleTxs =
        core.transactions.filter { it.timestampMillis in window.startMillis..window.endMillis }
      val cycleIncome =
        cycleTxs.filter { it.type == TransactionType.INCOME && it.goalId == null }.sumOf { it.amountCentavos }
      val cycleExpense =
        cycleTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCentavos }
      val paidBillsThisCycle =
        cycleTxs.filter { it.type == TransactionType.EXPENSE && it.billId != null }.sumOf { it.amountCentavos }

      val categoryMap = core.categories.associateBy { it.id }
      val cardMap = core.cards.associateBy { it.id }
      val filteredTxs =
        core.transactions.filter { tx ->
          val matchesCard =
            filter.selectedCardId == null ||
              tx.cardId == filter.selectedCardId ||
              tx.toCardId == filter.selectedCardId
          val matchesCat =
            filter.selectedCategoryId == null || tx.categoryId == filter.selectedCategoryId
          val matchesType = filter.selectedType == null || tx.type == filter.selectedType
          val query = filter.searchQuery.trim().lowercase()
          val matchesQuery =
            query.isEmpty() ||
              tx.note.lowercase().contains(query) ||
              (tx.categoryId?.let { categoryMap[it]?.name?.lowercase() }?.contains(query) == true) ||
              (cardMap[tx.cardId]?.name?.lowercase()?.contains(query) == true)
          matchesCard && matchesCat && matchesType && matchesQuery
        }

      val snapshot =
        AnalyticsEngine.compute(
          transactions = core.transactions,
          categories = core.categories,
          period = period,
          selectedCardId = analyticsCardId,
          payCycleWindow = window,
          nowMillis = now,
        )

      BudgetUiState(
        isLoading = false,
        cards = core.cards,
        categories = core.categories,
        transactions = core.transactions,
        filteredTransactions = filteredTxs,
        goals = core.goals,
        recurringRules = core.rules,
        bills = core.bills,
        urgentBills = urgentBills,
        pendingConfirmationRules = pendingConfirm,
        payCycleConfig = config,
        payCycleWindow = window,
        totalLiquidBalanceCentavos = liquidCardsTotal,
        cashBalanceCentavos = cashTotal,
        bankCardsBalanceCentavos = bankTotal,
        upcomingRecurringExpenseBeforePaydayCentavos = upcomingTotalBeforePayday,
        upcomingBillsBeforePaydayCentavos = upcomingBillsBeforePayday,
        paidBillsThisCycleCentavos = paidBillsThisCycle,
        safeToSpendCentavos = safeToSpend,
        todayExpenseCentavos = todayExpense,
        thisMonthExpenseCentavos = thisMonthExpense,
        currentCycleIncomeCentavos = cycleIncome,
        currentCycleExpenseCentavos = cycleExpense,
        ledgerFilter = filter,
        analyticsPeriod = period,
        analyticsCardId = analyticsCardId,
        analyticsSnapshot = snapshot,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BudgetUiState(),
    )

  init {
    viewModelScope.launch {
      repository.ensureDefaultCategoriesSeeded()
      val config = preferences.payCycleConfig.first()
      BudgetNotificationManager.ensureChannel(getApplication())
      if (config.notificationsEnabled) {
        BudgetNotificationManager.scheduleDailyReminder(getApplication(), config.reminderHour)
      }
      val posted = repository.processAutoPostRecurringRules()
      if (posted > 0) {
        tryEmitToast("Auto-posted $posted scheduled entry(ies)")
        if (config.notificationsEnabled) {
          BudgetNotificationManager.sendNotification(
            context = getApplication(),
            notificationId = 2001,
            title = "Scheduled Bills & Pay Updated",
            message = "Komorebi Budget automatically posted $posted scheduled transaction(s).",
          )
        }
      }
    }
  }

  fun refreshRecurringRules() {
    viewModelScope.launch {
      val posted = repository.processAutoPostRecurringRules()
      if (posted > 0) {
        tryEmitToast("Auto-posted $posted scheduled entry(ies)")
      }
    }
  }

  fun setSearchQuery(query: String) {
    filterState.value = filterState.value.copy(searchQuery = query)
  }

  fun setCardFilter(cardId: Long?) {
    filterState.value = filterState.value.copy(selectedCardId = cardId)
  }

  fun setCategoryFilter(categoryId: Long?) {
    filterState.value = filterState.value.copy(selectedCategoryId = categoryId)
  }

  fun setTypeFilter(type: TransactionType?) {
    filterState.value = filterState.value.copy(selectedType = type)
  }

  fun clearLedgerFilters() {
    filterState.value = LedgerFilterState()
  }

  fun setAnalyticsPeriod(period: AnalyticsPeriod) {
    analyticsPeriodState.value = period
  }

  fun setAnalyticsCardId(cardId: Long?) {
    analyticsCardIdState.value = cardId
  }

  fun saveCard(card: BankCard) {
    viewModelScope.launch {
      repository.saveBankCard(card)
      emitToast(
        message = if (card.id == 0L) "Added ${card.name}" else "Updated ${card.name}",
        mood = PokoMood.HAPPY,
      )
    }
  }

  fun archiveCard(cardId: Long) {
    viewModelScope.launch {
      repository.archiveCard(cardId)
      emitToast("Card archived")
    }
  }

  fun saveCategory(
    id: Long = 0L,
    name: String,
    type: CategoryType,
    iconKey: String,
    pastelColorKey: String,
    onSaved: ((Long) -> Unit)? = null,
  ) {
    viewModelScope.launch {
      val savedId =
        repository.saveCategory(
          Category(
            id = id,
            name = name.trim(),
            type = type,
            iconKey = iconKey,
            pastelColorKey = pastelColorKey,
            isDefault = false,
            sortOrder = 100,
          )
        )
      onSaved?.invoke(savedId)
      emitToast(if (id == 0L) "Category \"$name\" added" else "Updated \"$name\"")
    }
  }

  fun deleteCategory(categoryId: Long) {
    viewModelScope.launch {
      repository.deleteCategory(categoryId)
      emitToast("Category removed")
    }
  }

  fun recordDeposit(
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    isPaycheck: Boolean,
    timestampMillis: Long,
    goalSplits: List<GoalSplitAllocation>,
    deductSplitsFromCard: Boolean,
  ) {
    viewModelScope.launch {
      val goalsBefore = uiState.value.goals.associateBy { it.id }
      repository.recordDeposit(
        cardId = cardId,
        amountCentavos = amountCentavos,
        categoryId = categoryId,
        note = note,
        isPaycheck = isPaycheck,
        timestampMillis = timestampMillis,
        goalSplits = goalSplits,
        deductSplitsFromCard = deductSplitsFromCard,
      )
      val completedGoalName =
        goalSplits.firstNotNullOfOrNull { split ->
          val g = goalsBefore[split.goalId] ?: return@firstNotNullOfOrNull null
          if (!g.isCompleted && g.currentSavedCentavos + split.amountCentavos >= g.targetAmountCentavos) {
            g.name
          } else null
        }
      val formatted = CurrencyFormatter.formatPeso(amountCentavos)
      val splitSuffix =
        if (goalSplits.isNotEmpty()) " with ${goalSplits.size} goal split(s)" else ""
      when {
        completedGoalName != null ->
          emitToast(
            message = "$completedGoalName goal blossomed to 100%!",
            isCelebration = true,
            mood = PokoMood.HAPPY,
          )
        isPaycheck ->
          emitToast(
            message = "Salary logged: $formatted$splitSuffix",
            isCelebration = true,
            mood = PokoMood.HAPPY,
          )
        else ->
          emitToast(
            message = "Added $formatted$splitSuffix",
            isCelebration = goalSplits.isNotEmpty(),
            mood = PokoMood.HAPPY,
          )
      }
    }
  }

  fun recordExpense(
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    timestampMillis: Long,
  ) {
    viewModelScope.launch {
      repository.recordExpense(cardId, amountCentavos, categoryId, note, timestampMillis)
      emitToast("Logged ${CurrencyFormatter.formatPeso(amountCentavos)} expense")
    }
  }

  fun recordTransfer(
    fromCardId: Long,
    toCardId: Long,
    amountCentavos: Long,
    note: String,
    timestampMillis: Long,
  ) {
    viewModelScope.launch {
      repository.recordTransfer(fromCardId, toCardId, amountCentavos, note, timestampMillis)
      emitToast("Moved ${CurrencyFormatter.formatPeso(amountCentavos)}")
    }
  }

  fun updateTransaction(updated: LedgerTransaction) {
    viewModelScope.launch {
      repository.updateTransaction(updated)
      emitToast("Entry updated")
    }
  }

  fun deleteTransaction(transactionId: Long) {
    viewModelScope.launch {
      val deleted = repository.deleteTransaction(transactionId)
      if (deleted != null) {
        lastDeletedTransaction = deleted
        emitToast(
          message = "Entry removed",
          mood = PokoMood.CALM,
          canUndo = true,
        )
      }
    }
  }

  fun undoLastDelete() {
    val toRestore = lastDeletedTransaction ?: return
    lastDeletedTransaction = null
    viewModelScope.launch {
      repository.restoreTransaction(toRestore)
      emitToast("Entry restored!", mood = PokoMood.HAPPY)
    }
  }

  fun saveGoal(goal: SavingsGoal) {
    viewModelScope.launch {
      repository.saveGoal(goal)
      emitToast(
        message = if (goal.id == 0L) "Goal \"${goal.name}\" planted" else "Updated ${goal.name}",
        mood = if (goal.id == 0L) PokoMood.HAPPY else PokoMood.CALM,
      )
    }
  }

  fun deleteGoal(goalId: Long) {
    viewModelScope.launch {
      repository.deleteGoal(goalId)
      emitToast("Goal removed")
    }
  }

  fun contributeToGoal(goalId: Long, cardId: Long, amountCentavos: Long, note: String) {
    viewModelScope.launch {
      val goalBefore = uiState.value.goals.firstOrNull { it.id == goalId }
      val card = uiState.value.cards.firstOrNull { it.id == cardId }
      val succeeded = repository.contributeToGoal(goalId, cardId, amountCentavos, note)
      if (!succeeded) {
        val available = CurrencyFormatter.formatPeso(card?.balanceCentavos ?: 0L)
        emitToast(
          message = "Not enough balance on ${card?.name ?: "wallet"} ($available available)",
          isCelebration = false,
          mood = PokoMood.CALM,
        )
        return@launch
      }
      val justCompleted =
        goalBefore != null &&
          !goalBefore.isCompleted &&
          goalBefore.currentSavedCentavos + amountCentavos >= goalBefore.targetAmountCentavos
      if (justCompleted && goalBefore != null) {
        emitToast(
          message = "${goalBefore.name} reached 100%! Well nurtured.",
          isCelebration = true,
          mood = PokoMood.HAPPY,
        )
      } else {
        emitToast(
          message = "Saved ${CurrencyFormatter.formatPeso(amountCentavos)} to goal",
          isCelebration = false,
          mood = PokoMood.HAPPY,
        )
      }
    }
  }

  fun withdrawFromGoal(goalId: Long, cardId: Long, amountCentavos: Long, note: String) {
    viewModelScope.launch {
      val goalName = uiState.value.goals.firstOrNull { it.id == goalId }?.name ?: "goal"
      val withdrawn = repository.withdrawFromGoal(goalId, cardId, amountCentavos, note)
      if (withdrawn > 0L) {
        emitToast(
          message = "Moved ${CurrencyFormatter.formatPeso(withdrawn)} from $goalName to wallet",
          mood = PokoMood.CALM,
        )
      }
    }
  }

  fun harvestGoal(
    goalId: Long,
    cardId: Long,
    amountCentavos: Long,
    note: String,
    removeGoalAfter: Boolean,
  ) {
    viewModelScope.launch {
      val goal = uiState.value.goals.firstOrNull { it.id == goalId }
      val goalName = goal?.name ?: "goal"
      val cardName = uiState.value.cards.firstOrNull { it.id == cardId }?.name ?: "wallet"
      val savedBefore = goal?.currentSavedCentavos ?: 0L
      val harvested =
        repository.withdrawFromGoal(
          goalId = goalId,
          cardId = cardId,
          amountCentavos = amountCentavos,
          note = note.ifBlank { "Harvested from $goalName" },
        )
      if (harvested > 0L) {
        if (removeGoalAfter && harvested >= savedBefore) {
          repository.deleteGoal(goalId)
        }
        emitToast(
          message = "Harvested ${CurrencyFormatter.formatPeso(harvested)} from $goalName to $cardName!",
          isCelebration = true,
          mood = PokoMood.HAPPY,
        )
      }
    }
  }

  fun saveRecurringRule(rule: RecurringRule) {
    viewModelScope.launch {
      repository.saveRecurringRule(rule)
      emitToast(if (rule.id == 0L) "Scheduled \"${rule.title}\"" else "Updated ${rule.title}")
    }
  }

  fun toggleRecurringRule(ruleId: Long) {
    viewModelScope.launch { repository.toggleRecurringRuleActive(ruleId) }
  }

  fun deleteRecurringRule(ruleId: Long) {
    viewModelScope.launch {
      repository.deleteRecurringRule(ruleId)
      emitToast("Schedule deleted")
    }
  }

  fun postRecurringNow(ruleId: Long) {
    viewModelScope.launch {
      repository.postRecurringRuleNow(ruleId)
      emitToast("Posted scheduled entry", mood = PokoMood.HAPPY)
    }
  }

  fun skipRecurringCycle(ruleId: Long) {
    viewModelScope.launch {
      repository.skipRecurringRuleCycle(ruleId)
      emitToast("Skipped to next due date")
    }
  }

  fun saveBill(bill: Bill) {
    viewModelScope.launch {
      repository.saveBill(bill)
      emitToast(
        message = if (bill.id == 0L) "Added bill \"${bill.title}\"" else "Updated ${bill.title}",
        mood = PokoMood.HAPPY,
      )
    }
  }

  fun deleteBill(billId: Long) {
    viewModelScope.launch {
      repository.deleteBill(billId)
      emitToast("Bill removed")
    }
  }

  fun toggleBillPaused(billId: Long) {
    viewModelScope.launch {
      repository.toggleBillPaused(billId)
      emitToast("Bill status updated")
    }
  }

  fun payBill(
    billId: Long,
    cardId: Long,
    actualAmountCentavos: Long,
    paidAtMillis: Long,
    note: String,
  ) {
    viewModelScope.launch {
      val updated =
        repository.payBill(
          billId = billId,
          cardId = cardId,
          actualAmountCentavos = actualAmountCentavos,
          paidAtMillis = paidAtMillis,
          note = note,
        )
      if (updated != null) {
        val formatted = CurrencyFormatter.formatPeso(actualAmountCentavos)
        val completedInstallment =
          updated.kind == BillKind.INSTALLMENT && updated.status == BillStatus.COMPLETED
        val message =
          when {
            completedInstallment -> "${updated.title} fully paid off! ($formatted)"
            updated.status == BillStatus.COMPLETED -> "Paid ${updated.title}: $formatted"
            updated.kind == BillKind.INSTALLMENT && updated.totalInstallments != null ->
              "Paid ${updated.title} (${updated.paidInstallments}/${updated.totalInstallments}): $formatted"
            else -> "Paid ${updated.title}: $formatted"
          }
        emitToast(
          message = message,
          isCelebration = completedInstallment || updated.status == BillStatus.COMPLETED,
          mood = PokoMood.HAPPY,
        )
      }
    }
  }

  fun skipBillCycle(billId: Long) {
    viewModelScope.launch {
      repository.skipBillCycle(billId)
      emitToast("Skipped bill to next cycle")
    }
  }

  fun updatePayCycleConfig(config: PayCycleConfig) {
    viewModelScope.launch {
      preferences.updatePayCycleConfig(config)
      if (config.notificationsEnabled) {
        BudgetNotificationManager.scheduleDailyReminder(getApplication(), config.reminderHour)
      } else {
        BudgetNotificationManager.cancelDailyReminder(getApplication())
      }
      emitToast("Settings saved", mood = PokoMood.HAPPY)
    }
  }

  fun completeWelcomeSetup(config: PayCycleConfig) {
    viewModelScope.launch {
      preferences.updatePayCycleConfig(config.copy(onboardingDismissed = true))
      if (config.notificationsEnabled) {
        BudgetNotificationManager.scheduleDailyReminder(getApplication(), config.reminderHour)
      }
    }
  }

  fun toggleDarkMode(enabled: Boolean) {
    viewModelScope.launch { preferences.setDarkMode(enabled) }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      preferences.setNotificationsEnabled(enabled)
      if (enabled) {
        BudgetNotificationManager.scheduleDailyReminder(
          getApplication(),
          uiState.value.payCycleConfig.reminderHour,
        )
      } else {
        BudgetNotificationManager.cancelDailyReminder(getApplication())
      }
    }
  }

  fun setReminderHour(hour: Int) {
    viewModelScope.launch {
      preferences.setReminderHour(hour)
      if (uiState.value.payCycleConfig.notificationsEnabled) {
        BudgetNotificationManager.scheduleDailyReminder(getApplication(), hour)
      }
    }
  }

  fun setMonthlyBudgetCentavos(amountCentavos: Long) {
    viewModelScope.launch {
      preferences.setMonthlyBudgetCentavos(amountCentavos)
      emitToast(
        message =
          if (amountCentavos > 0L)
            "Monthly guide set to ${CurrencyFormatter.formatPesoCompact(amountCentavos)}"
          else "Monthly budget guide cleared",
        mood = PokoMood.HAPPY,
      )
    }
  }

  fun sendTestNotification() {
    val state = uiState.value
    val msg =
      if (state.payCycleConfig.showPaydayCountdown) {
        val days = state.payCycleWindow.daysUntilNextPayday
        if (days == 0) "Today is ${state.payCycleWindow.nextPaydayLabel}! Safe to Spend: ${CurrencyFormatter.formatPeso(state.safeToSpendCentavos)}."
        else "${days}d until ${state.payCycleWindow.nextPaydayLabel}. Safe to Spend: ${CurrencyFormatter.formatPeso(state.safeToSpendCentavos)}."
      } else {
        "Safe to Spend: ${CurrencyFormatter.formatPeso(state.safeToSpendCentavos)} • Cash & Cards: ${CurrencyFormatter.formatPeso(state.totalLiquidBalanceCentavos)}."
      }
    val sent =
      BudgetNotificationManager.sendNotification(
        context = getApplication(),
        notificationId = 9001,
        title = "Komorebi Budget Reminder",
        message = msg,
      )
    viewModelScope.launch {
      emitToast(
        message =
          if (sent) "Notification sent to your phone!"
          else "Please allow Notification permission in Android settings.",
        mood = if (sent) PokoMood.HAPPY else PokoMood.CALM,
      )
    }
  }

  fun dismissOnboarding() {
    viewModelScope.launch { preferences.dismissOnboarding() }
  }

  fun reopenWelcome() {
    viewModelScope.launch { preferences.reopenWelcome() }
  }

  fun clearLedgerRecords() {
    lastDeletedTransaction = null
    filterState.value = LedgerFilterState()
    analyticsCardIdState.value = null
    viewModelScope.launch {
      repository.clearLedgerRecords()
      emitToast("Records cleared — ready for a fresh start!", mood = PokoMood.CALM)
    }
  }

  fun resetAllSanctuaryData() {
    lastDeletedTransaction = null
    filterState.value = LedgerFilterState()
    analyticsCardIdState.value = null
    viewModelScope.launch {
      repository.resetAllSanctuaryData()
      preferences.setMonthlyBudgetCentavos(0L)
      emitToast("Sanctuary reset to a clean slate!", mood = PokoMood.CALM)
    }
  }
}
