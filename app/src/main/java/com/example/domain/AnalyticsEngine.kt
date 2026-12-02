package com.example.domain

import com.example.data.model.AnalyticsPeriod
import com.example.data.model.Category
import com.example.data.model.IconKey
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CategorySpendSlice(
  val categoryId: Long?,
  val categoryName: String,
  val iconKey: String,
  val pastelColorKey: String,
  val amountCentavos: Long,
  val sharePercent: Float,
  val transactionCount: Int,
)

data class PeriodCashflowBar(
  val label: String,
  val incomeCentavos: Long,
  val expenseCentavos: Long,
)

data class DailySpendPoint(
  val dayLabel: String,
  val expenseCentavos: Long,
  val isToday: Boolean = false,
)

data class AnalyticsSnapshot(
  val totalIncomeCentavos: Long,
  val totalExpenseCentavos: Long,
  val totalGoalSavedCentavos: Long,
  val netCashflowCentavos: Long,
  val savingsRatePercent: Int,
  val dailyBurnRateCentavos: Long,
  val recurringExpenseCentavos: Long,
  val discretionaryExpenseCentavos: Long,
  val thisMonthExpenseCentavos: Long,
  val expenseDeltaPercent: Int?,
  val biggestExpenseAmountCentavos: Long,
  val biggestExpenseLabel: String?,
  val calmDaysInWeekCount: Int,
  val categorySlices: List<CategorySpendSlice>,
  val dailySpendBars: List<DailySpendPoint>,
  val periodBars: List<PeriodCashflowBar>,
  val topCategory: CategorySpendSlice?,
)

object AnalyticsEngine {
  private val monthShortFormat = SimpleDateFormat("MMM", Locale.getDefault())
  private val dayShortFormat = SimpleDateFormat("EEE", Locale.getDefault())

  fun compute(
    transactions: List<LedgerTransaction>,
    categories: List<Category>,
    period: AnalyticsPeriod,
    selectedCardId: Long?,
    payCycleWindow: PayCycleWindow,
    nowMillis: Long = System.currentTimeMillis(),
  ): AnalyticsSnapshot {
    val categoryMap = categories.associateBy { it.id }

    val (startMillis, endMillis) =
      when (period) {
        AnalyticsPeriod.CURRENT_PAY_CYCLE ->
          payCycleWindow.startMillis to payCycleWindow.endMillis
        AnalyticsPeriod.THIS_MONTH ->
          PayCycleCalculator.monthStart(nowMillis) to PayCycleCalculator.monthEnd(nowMillis)
        AnalyticsPeriod.LAST_3_MONTHS ->
          PayCycleCalculator.monthsAgoStart(2, nowMillis) to PayCycleCalculator.monthEnd(nowMillis)
        AnalyticsPeriod.ALL_TIME -> 0L to Long.MAX_VALUE
      }

    val cardFiltered =
      transactions.filter { tx ->
        selectedCardId == null || tx.cardId == selectedCardId || tx.toCardId == selectedCardId
      }

    val filtered =
      cardFiltered.filter { tx -> tx.timestampMillis in startMillis..endMillis }

    // Exclude goal withdrawals (INCOME with goalId != null) from earned income totals
    val incomeTotal =
      filtered.filter { it.type == TransactionType.INCOME && it.goalId == null }.sumOf { it.amountCentavos }
    val expenses = filtered.filter { it.type == TransactionType.EXPENSE }
    val expenseTotal = expenses.sumOf { it.amountCentavos }
    val goalSavedTotal =
      filtered.filter { it.type == TransactionType.GOAL_CONTRIBUTION }.sumOf { it.amountCentavos }

    val netCashflow = incomeTotal - expenseTotal
    val savingsRate =
      if (incomeTotal > 0L) {
        val saved = (incomeTotal - expenseTotal).coerceAtLeast(0L)
        ((saved * 100.0) / incomeTotal).toInt().coerceIn(0, 100)
      } else {
        0
      }

    val effectiveStart =
      if (period == AnalyticsPeriod.ALL_TIME) {
        filtered.minOfOrNull { it.timestampMillis } ?: nowMillis
      } else {
        startMillis
      }
    val spanDays =
      (((minOf(nowMillis, endMillis) - effectiveStart) / 86_400_000L) + 1L).coerceAtLeast(1L)
    val dailyBurn = expenseTotal / spanDays

    val recurringExpense = expenses.filter { it.recurringRuleId != null }.sumOf { it.amountCentavos }
    val discretionaryExpense = expenseTotal - recurringExpense

    val curMonthStart = PayCycleCalculator.monthStart(nowMillis)
    val curMonthEnd = PayCycleCalculator.monthEnd(nowMillis)
    val thisMonthExpense =
      cardFiltered
        .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in curMonthStart..curMonthEnd }
        .sumOf { it.amountCentavos }

    val previousExpenseTotal: Long? =
      when (period) {
        AnalyticsPeriod.THIS_MONTH -> {
          val prevStart = PayCycleCalculator.monthsAgoStart(1, nowMillis)
          val prevEnd = PayCycleCalculator.monthEnd(prevStart)
          cardFiltered
            .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in prevStart..prevEnd }
            .sumOf { it.amountCentavos }
        }
        AnalyticsPeriod.CURRENT_PAY_CYCLE -> {
          val duration = (endMillis - startMillis).coerceAtLeast(86_400_000L)
          val prevStart = startMillis - duration - 1L
          val prevEnd = startMillis - 1L
          cardFiltered
            .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in prevStart..prevEnd }
            .sumOf { it.amountCentavos }
        }
        else -> null
      }
    val expenseDeltaPercent =
      if (previousExpenseTotal != null && previousExpenseTotal > 0L) {
        (((expenseTotal - previousExpenseTotal) * 100.0) / previousExpenseTotal).toInt()
      } else null

    val biggestTx = expenses.maxByOrNull { it.amountCentavos }
    val biggestLabel =
      biggestTx?.let { tx ->
        tx.note.ifBlank { tx.categoryId?.let { categoryMap[it]?.name } ?: "Expense" }
      }

    val slices =
      expenses
        .groupBy { it.categoryId }
        .map { (catId, txs) ->
          val cat = catId?.let { categoryMap[it] }
          val sum = txs.sumOf { it.amountCentavos }
          val share = if (expenseTotal > 0L) (sum.toFloat() / expenseTotal.toFloat()) * 100f else 0f
          CategorySpendSlice(
            categoryId = catId,
            categoryName = cat?.name ?: "Other",
            iconKey = cat?.iconKey ?: IconKey.SPARKLE.name,
            pastelColorKey = cat?.pastelColorKey ?: PastelColorKey.CLAY_TERRACOTTA.name,
            amountCentavos = sum,
            sharePercent = share,
            transactionCount = txs.size,
          )
        }
        .sortedByDescending { it.amountCentavos }

    val dailyBars = computeLast7DaysBars(cardFiltered, nowMillis)
    val calmDays = dailyBars.count { it.expenseCentavos == 0L }
    val periodBars = computeMonthlyBars(transactions, selectedCardId, nowMillis)

    return AnalyticsSnapshot(
      totalIncomeCentavos = incomeTotal,
      totalExpenseCentavos = expenseTotal,
      totalGoalSavedCentavos = goalSavedTotal,
      netCashflowCentavos = netCashflow,
      savingsRatePercent = savingsRate,
      dailyBurnRateCentavos = dailyBurn,
      recurringExpenseCentavos = recurringExpense,
      discretionaryExpenseCentavos = discretionaryExpense,
      thisMonthExpenseCentavos = thisMonthExpense,
      expenseDeltaPercent = expenseDeltaPercent,
      biggestExpenseAmountCentavos = biggestTx?.amountCentavos ?: 0L,
      biggestExpenseLabel = biggestLabel,
      calmDaysInWeekCount = calmDays,
      categorySlices = slices,
      dailySpendBars = dailyBars,
      periodBars = periodBars,
      topCategory = slices.firstOrNull(),
    )
  }

  private fun computeLast7DaysBars(
    cardFiltered: List<LedgerTransaction>,
    nowMillis: Long,
  ): List<DailySpendPoint> {
    val result = mutableListOf<DailySpendPoint>()
    for (offset in 6 downTo 0) {
      val dayMillis = nowMillis - offset * 86_400_000L
      val start = PayCycleCalculator.startOfDay(dayMillis)
      val end = PayCycleCalculator.endOfDay(dayMillis)
      val label = dayShortFormat.format(Date(start)).take(3)
      val exp =
        cardFiltered
          .filter { it.type == TransactionType.EXPENSE && it.timestampMillis in start..end }
          .sumOf { it.amountCentavos }
      result.add(
        DailySpendPoint(
          dayLabel = label,
          expenseCentavos = exp,
          isToday = offset == 0,
        )
      )
    }
    return result
  }

  private fun computeMonthlyBars(
    transactions: List<LedgerTransaction>,
    selectedCardId: Long?,
    nowMillis: Long,
  ): List<PeriodCashflowBar> {
    val result = mutableListOf<PeriodCashflowBar>()
    for (offset in 5 downTo 0) {
      val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, -offset)
      }
      val start = PayCycleCalculator.monthStart(cal.timeInMillis)
      val end = PayCycleCalculator.monthEnd(cal.timeInMillis)
      val label = monthShortFormat.format(Date(start))
      val inMonth =
        transactions.filter { tx ->
          val matchesCard =
            selectedCardId == null || tx.cardId == selectedCardId || tx.toCardId == selectedCardId
          matchesCard && tx.timestampMillis in start..end
        }
      val inc =
        inMonth.filter { it.type == TransactionType.INCOME && it.goalId == null }.sumOf { it.amountCentavos }
      val exp = inMonth.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCentavos }
      result.add(PeriodCashflowBar(label = label, incomeCentavos = inc, expenseCentavos = exp))
    }
    return result
  }
}
