package com.example

import com.example.data.model.AnalyticsPeriod
import com.example.data.model.BillFrequency
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LedgerTransaction
import com.example.data.model.PayCycleType
import com.example.data.model.RecurringFrequency
import com.example.data.model.TransactionType
import com.example.domain.AnalyticsEngine
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.domain.PayCycleConfig
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `peso formatting and parsing stays exact in centavos`() {
    assertEquals(500000L, CurrencyFormatter.parsePesoToCentavos("5000"))
    assertEquals(500050L, CurrencyFormatter.parsePesoToCentavos("₱5,000.50"))
    assertEquals("₱5,000.00", CurrencyFormatter.formatPeso(500000L))
    assertEquals("+₱5,000.00", CurrencyFormatter.formatPeso(500000L, includeSign = true))
  }

  @Test
  fun `custom user payday 10th and 25th computes accurate window`() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 18, 12, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val config =
      PayCycleConfig(
        cycleType = PayCycleType.SEMI_MONTHLY,
        firstPayDay = 10,
        secondPayDay = 25,
        isEndOfMonthSecond = false,
      )
    val window = PayCycleCalculator.computeCurrentWindow(config, cal.timeInMillis)
    assertEquals(7, window.daysUntilNextPayday)
    assertTrue(window.nextPaydayLabel.contains("25"))
  }

  @Test
  fun `weekly payday schedule computes 7-day cycle from chosen weekday`() {
    val wednesday = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 2, 10, 0, 0) // Dec 2, 2026 is Wednesday
      set(Calendar.MILLISECOND, 0)
    }
    val config =
      PayCycleConfig(
        cycleType = PayCycleType.WEEKLY,
        weeklyPayDayOfWeek = Calendar.FRIDAY,
      )
    val window = PayCycleCalculator.computeCurrentWindow(config, wednesday.timeInMillis)
    assertEquals(2, window.daysUntilNextPayday)
    assertTrue(window.nextPaydayLabel.contains("4"))
  }

  @Test
  fun `semi-monthly recurring rule advances across user chosen dates`() {
    val nov10 = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 10, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val next =
      PayCycleCalculator.advanceRecurringDueDate(
        currentDueMillis = nov10,
        frequency = RecurringFrequency.SEMI_MONTHLY,
        dayPrimary = 10,
        daySecondary = 25,
        isEndOfMonthSecondary = false,
      )
    val nextCal = Calendar.getInstance().apply { timeInMillis = next }
    assertEquals(25, nextCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(Calendar.NOVEMBER, nextCal.get(Calendar.MONTH))
  }

  @Test
  fun `analytics engine aggregates income expenses and category shares`() {
    val now = System.currentTimeMillis()
    val categories =
      listOf(
        Category(id = 1L, name = "Lunch", type = CategoryType.EXPENSE),
        Category(id = 2L, name = "Salary", type = CategoryType.INCOME),
      )
    val transactions =
      listOf(
        LedgerTransaction(
          id = 1L,
          type = TransactionType.INCOME,
          amountCentavos = 1000000L,
          cardId = 1L,
          categoryId = 2L,
          timestampMillis = now,
        ),
        LedgerTransaction(
          id = 2L,
          type = TransactionType.EXPENSE,
          amountCentavos = 250000L,
          cardId = 1L,
          categoryId = 1L,
          timestampMillis = now,
        ),
      )
    val window = PayCycleCalculator.computeCurrentWindow(PayCycleConfig(), now)
    val snapshot =
      AnalyticsEngine.compute(
        transactions = transactions,
        categories = categories,
        period = AnalyticsPeriod.ALL_TIME,
        selectedCardId = null,
        payCycleWindow = window,
        nowMillis = now,
      )
    assertEquals(1000000L, snapshot.totalIncomeCentavos)
    assertEquals(250000L, snapshot.totalExpenseCentavos)
    assertEquals(75, snapshot.savingsRatePercent)
    assertEquals(1, snapshot.categorySlices.size)
    assertEquals(100f, snapshot.categorySlices.first().sharePercent, 0.01f)
    assertEquals(7, snapshot.dailySpendBars.size)
    assertEquals(6, snapshot.calmDaysInWeekCount)
  }

  @Test
  fun `analytics engine excludes goal withdrawals from earned income`() {
    val now = System.currentTimeMillis()
    val transactions =
      listOf(
        LedgerTransaction(
          id = 1L,
          type = TransactionType.INCOME,
          amountCentavos = 500000L,
          cardId = 1L,
          goalId = null,
          timestampMillis = now,
        ),
        LedgerTransaction(
          id = 2L,
          type = TransactionType.INCOME,
          amountCentavos = 200000L,
          cardId = 1L,
          goalId = 10L, // withdrawal from goal
          timestampMillis = now,
        ),
      )
    val window = PayCycleCalculator.computeCurrentWindow(PayCycleConfig(), now)
    val snapshot =
      AnalyticsEngine.compute(
        transactions = transactions,
        categories = emptyList(),
        period = AnalyticsPeriod.ALL_TIME,
        selectedCardId = null,
        payCycleWindow = window,
        nowMillis = now,
      )
    assertEquals(500000L, snapshot.totalIncomeCentavos)
  }

  @Test
  fun `bill due date advances monthly and daysUntilDue detects overdue and upcoming`() {
    val dec1 = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 1, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val dec4 = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 4, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    assertEquals(3, PayCycleCalculator.daysUntilDue(dec4, dec1))
    assertEquals(-3, PayCycleCalculator.daysUntilDue(dec1, dec4))

    val nextMonth =
      PayCycleCalculator.advanceBillDueDate(
        currentDueMillis = dec4,
        frequency = BillFrequency.MONTHLY,
        dayPrimary = 4,
        daySecondary = null,
        isEndOfMonthSecondary = false,
      )
    val nextCal = Calendar.getInstance().apply { timeInMillis = nextMonth }
    assertEquals(Calendar.JANUARY, nextCal.get(Calendar.MONTH))
    assertEquals(2027, nextCal.get(Calendar.YEAR))
    assertEquals(4, nextCal.get(Calendar.DAY_OF_MONTH))
  }
}
