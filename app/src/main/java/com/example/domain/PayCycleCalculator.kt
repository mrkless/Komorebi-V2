package com.example.domain

import com.example.data.model.BillFrequency
import com.example.data.model.PayCycleType
import com.example.data.model.RecurringFrequency
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PayCycleConfig(
  val cycleType: PayCycleType = PayCycleType.SEMI_MONTHLY,
  val weeklyPayDayOfWeek: Int = Calendar.FRIDAY,
  val firstPayDay: Int = 15,
  val secondPayDay: Int = 30,
  val isEndOfMonthSecond: Boolean = true,
  val biWeeklyAnchorMillis: Long = defaultBiWeeklyAnchor(),
  val adjustForWeekends: Boolean = false,
  val darkModeEnabled: Boolean = false,
  val onboardingDismissed: Boolean = false,
  val notificationsEnabled: Boolean = true,
  val showPaydayCountdown: Boolean = false,
  val reminderHour: Int = 20,
  val monthlyBudgetCentavos: Long = 0L,
)

data class PayCycleWindow(
  val startMillis: Long,
  val endMillis: Long,
  val nextPaydayMillis: Long,
  val daysUntilNextPayday: Int,
  val nextPaydayLabel: String,
  val periodTitle: String,
)

private fun defaultBiWeeklyAnchor(): Long {
  val cal = Calendar.getInstance()
  cal.set(Calendar.DAY_OF_MONTH, 15)
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  return cal.timeInMillis
}

object PayCycleCalculator {
  private val shortDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
  private val fullDateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

  fun startOfDay(millis: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun endOfDay(millis: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    return cal.timeInMillis
  }

  fun monthStart(millis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return startOfDay(cal.timeInMillis)
  }

  fun monthEnd(millis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
    return endOfDay(cal.timeInMillis)
  }

  fun monthsAgoStart(monthsAgo: Int, nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    cal.add(Calendar.MONTH, -monthsAgo)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return startOfDay(cal.timeInMillis)
  }

  fun formatShortDate(millis: Long): String = shortDateFormat.format(Date(millis))

  fun formatFullDate(millis: Long): String = fullDateFormat.format(Date(millis))

  fun formatDayGroupHeader(millis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val today = startOfDay(nowMillis)
    val yesterday = startOfDay(today - 86_400_000L)
    val target = startOfDay(millis)
    return when (target) {
      today -> "Today"
      yesterday -> "Yesterday"
      else -> fullDateFormat.format(Date(millis))
    }
  }

  enum class DayMoment(
    val meadowSubtitle: String,
    val lanternSubtitle: String,
    val meadowWhisper: String,
    val lanternWhisper: String,
    val suggestLantern: Boolean = false,
  ) {
    MORNING(
      meadowSubtitle = "Morning Dew • Cozy Ledger",
      lanternSubtitle = "Dawn Lantern • Cozy Ledger",
      meadowWhisper = "Good morning — fresh dew on your meadow ledger.",
      lanternWhisper = "Early morning stillness — warm lantern light before dawn.",
    ),
    AFTERNOON(
      meadowSubtitle = "Afternoon Sun • Cozy Ledger",
      lanternSubtitle = "Shaded Lantern • Cozy Ledger",
      meadowWhisper = "Sunlit afternoon — keep a gentle, steady pace today.",
      lanternWhisper = "Cozy lantern shade for a quiet afternoon check-in.",
    ),
    DUSK(
      meadowSubtitle = "Golden Dusk • Cozy Ledger",
      lanternSubtitle = "Evening Lantern • Cozy Ledger",
      meadowWhisper = "Evening is settling in — tap the sun above to light the lantern.",
      lanternWhisper = "Warm evening glow — fireflies are waking outside.",
      suggestLantern = true,
    ),
    NIGHT(
      meadowSubtitle = "Starlit Meadow • Cozy Ledger",
      lanternSubtitle = "Lantern Sanctuary • Cozy Ledger",
      meadowWhisper = "Late night calm — tap the sun above for warm Lantern Night.",
      lanternWhisper = "Quiet night — Poko keeps watch over your cozy ledger.",
      suggestLantern = true,
    ),
  }

  fun currentDayMoment(nowMillis: Long = System.currentTimeMillis()): DayMoment {
    val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
      in 5..11 -> DayMoment.MORNING
      in 12..16 -> DayMoment.AFTERNOON
      in 17..20 -> DayMoment.DUSK
      else -> DayMoment.NIGHT
    }
  }

  private fun resolveDayInMonth(year: Int, month: Int, desiredDay: Int, isEndOfMonth: Boolean): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val actualDay = if (isEndOfMonth) maxDay else desiredDay.coerceIn(1, maxDay)
    cal.set(Calendar.DAY_OF_MONTH, actualDay)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  private fun shiftForWeekendIfEnabled(millis: Long, adjustForWeekends: Boolean): Long {
    if (!adjustForWeekends) return millis
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.SATURDAY -> {
        cal.add(Calendar.DAY_OF_MONTH, -1)
        cal.timeInMillis
      }
      Calendar.SUNDAY -> {
        cal.add(Calendar.DAY_OF_MONTH, -2)
        cal.timeInMillis
      }
      else -> millis
    }
  }

  fun computeCurrentWindow(
    config: PayCycleConfig,
    nowMillis: Long = System.currentTimeMillis(),
  ): PayCycleWindow {
    val today = startOfDay(nowMillis)
    val todayCal = Calendar.getInstance().apply { timeInMillis = today }
    val year = todayCal.get(Calendar.YEAR)
    val month = todayCal.get(Calendar.MONTH)

    return when (config.cycleType) {
      PayCycleType.SEMI_MONTHLY -> {
        val candidates = mutableListOf<Long>()
        for (offset in -1..1) {
          val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offset)
          }
          val y = c.get(Calendar.YEAR)
          val m = c.get(Calendar.MONTH)
          val d1 = shiftForWeekendIfEnabled(
            resolveDayInMonth(y, m, config.firstPayDay, false),
            config.adjustForWeekends,
          )
          val d2 = shiftForWeekendIfEnabled(
            resolveDayInMonth(y, m, config.secondPayDay, config.isEndOfMonthSecond),
            config.adjustForWeekends,
          )
          candidates.add(d1)
          if (d2 != d1) candidates.add(d2)
        }
        val sorted = candidates.distinct().sorted()
        val lastPayday = sorted.lastOrNull { it <= today } ?: sorted.first()
        val nextPayday = sorted.firstOrNull { it > today } ?: sorted.last()
        val daysLeft = ((nextPayday - today) / 86_400_000L).toInt().coerceAtLeast(0)
        PayCycleWindow(
          startMillis = lastPayday,
          endMillis = endOfDay(nextPayday - 86_400_000L),
          nextPaydayMillis = nextPayday,
          daysUntilNextPayday = daysLeft,
          nextPaydayLabel = "${formatShortDate(nextPayday)} Payday",
          periodTitle = "${formatShortDate(lastPayday)} – ${formatShortDate(nextPayday)}",
        )
      }

      PayCycleType.MONTHLY -> {
        val candidates = (-1..1).map { offset ->
          val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offset)
          }
          shiftForWeekendIfEnabled(
            resolveDayInMonth(
              c.get(Calendar.YEAR),
              c.get(Calendar.MONTH),
              config.firstPayDay,
              config.firstPayDay >= 31,
            ),
            config.adjustForWeekends,
          )
        }.sorted()
        val lastPayday = candidates.lastOrNull { it <= today } ?: candidates.first()
        val nextPayday = candidates.firstOrNull { it > today } ?: candidates.last()
        val daysLeft = ((nextPayday - today) / 86_400_000L).toInt().coerceAtLeast(0)
        PayCycleWindow(
          startMillis = lastPayday,
          endMillis = endOfDay(nextPayday - 86_400_000L),
          nextPaydayMillis = nextPayday,
          daysUntilNextPayday = daysLeft,
          nextPaydayLabel = "${formatShortDate(nextPayday)} Payday",
          periodTitle = "${formatShortDate(lastPayday)} – ${formatShortDate(nextPayday)}",
        )
      }

      PayCycleType.WEEKLY -> {
        val targetDow = config.weeklyPayDayOfWeek.coerceIn(Calendar.SUNDAY, Calendar.SATURDAY)
        val cal = Calendar.getInstance().apply { timeInMillis = today }
        while (cal.get(Calendar.DAY_OF_WEEK) != targetDow) {
          cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        val lastPayday = startOfDay(cal.timeInMillis)
        val nextPayday = lastPayday + 7L * 86_400_000L
        val daysLeft = ((nextPayday - today) / 86_400_000L).toInt().coerceAtLeast(0)
        PayCycleWindow(
          startMillis = lastPayday,
          endMillis = endOfDay(nextPayday - 86_400_000L),
          nextPaydayMillis = nextPayday,
          daysUntilNextPayday = daysLeft,
          nextPaydayLabel = "${formatShortDate(nextPayday)} Payday",
          periodTitle = "${formatShortDate(lastPayday)} – ${formatShortDate(nextPayday)}",
        )
      }

      PayCycleType.BI_WEEKLY -> {
        val stepMillis = 14L * 86_400_000L
        var anchor = startOfDay(config.biWeeklyAnchorMillis)
        while (anchor > today) {
          anchor -= stepMillis
        }
        while (anchor + stepMillis <= today) {
          anchor += stepMillis
        }
        val nextPayday = anchor + stepMillis
        val daysLeft = ((nextPayday - today) / 86_400_000L).toInt().coerceAtLeast(0)
        PayCycleWindow(
          startMillis = anchor,
          endMillis = endOfDay(nextPayday - 86_400_000L),
          nextPaydayMillis = nextPayday,
          daysUntilNextPayday = daysLeft,
          nextPaydayLabel = "${formatShortDate(nextPayday)} Payday",
          periodTitle = "${formatShortDate(anchor)} – ${formatShortDate(nextPayday)}",
        )
      }
    }
  }

  fun advanceRecurringDueDate(
    currentDueMillis: Long,
    frequency: RecurringFrequency,
    dayPrimary: Int,
    daySecondary: Int?,
    isEndOfMonthSecondary: Boolean,
  ): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = startOfDay(currentDueMillis) }
    return when (frequency) {
      RecurringFrequency.DAILY -> {
        cal.add(Calendar.DAY_OF_MONTH, 1)
        cal.timeInMillis
      }
      RecurringFrequency.WEEKLY -> {
        cal.add(Calendar.DAY_OF_MONTH, 7)
        cal.timeInMillis
      }
      RecurringFrequency.MONTHLY -> {
        cal.add(Calendar.MONTH, 1)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, dayPrimary.coerceIn(1, maxDay))
        cal.timeInMillis
      }
      RecurringFrequency.YEARLY -> {
        cal.add(Calendar.YEAR, 1)
        cal.timeInMillis
      }
      RecurringFrequency.SEMI_MONTHLY -> {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val d1 = dayPrimary.coerceIn(1, 31)
        val d2 = daySecondary?.coerceIn(1, 31) ?: 30
        val candidates = mutableListOf<Long>()
        for (offset in 0..1) {
          val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offset)
          }
          val cy = c.get(Calendar.YEAR)
          val cm = c.get(Calendar.MONTH)
          candidates.add(resolveDayInMonth(cy, cm, d1, false))
          candidates.add(resolveDayInMonth(cy, cm, d2, isEndOfMonthSecondary))
        }
        val sorted = candidates.distinct().sorted()
        sorted.firstOrNull { it > startOfDay(currentDueMillis) }
          ?: run {
            val nextMonthCal = Calendar.getInstance().apply {
              timeInMillis = startOfDay(currentDueMillis)
              add(Calendar.MONTH, 1)
            }
            resolveDayInMonth(
              nextMonthCal.get(Calendar.YEAR),
              nextMonthCal.get(Calendar.MONTH),
              minOf(d1, currentDay),
              false,
            )
          }
      }
    }
  }

  fun daysUntilDue(dueMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
    val today = startOfDay(nowMillis)
    val due = startOfDay(dueMillis)
    return ((due - today) / 86_400_000L).toInt()
  }

  fun advanceBillDueDate(
    currentDueMillis: Long,
    frequency: BillFrequency,
    dayPrimary: Int,
    daySecondary: Int?,
    isEndOfMonthSecondary: Boolean,
  ): Long {
    val recurringFreq =
      when (frequency) {
        BillFrequency.ONE_TIME -> return startOfDay(currentDueMillis)
        BillFrequency.WEEKLY -> RecurringFrequency.WEEKLY
        BillFrequency.SEMI_MONTHLY -> RecurringFrequency.SEMI_MONTHLY
        BillFrequency.MONTHLY -> RecurringFrequency.MONTHLY
        BillFrequency.YEARLY -> RecurringFrequency.YEARLY
      }
    return advanceRecurringDueDate(
      currentDueMillis = currentDueMillis,
      frequency = recurringFreq,
      dayPrimary = dayPrimary,
      daySecondary = daySecondary,
      isEndOfMonthSecondary = isEndOfMonthSecondary,
    )
  }
}
