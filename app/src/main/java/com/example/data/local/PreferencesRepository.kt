package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PayCycleType
import com.example.domain.PayCycleConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "komorebi_prefs")

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val CYCLE_TYPE = stringPreferencesKey("cycle_type")
    val WEEKLY_PAY_DAY = intPreferencesKey("weekly_pay_day")
    val FIRST_PAY_DAY = intPreferencesKey("first_pay_day")
    val SECOND_PAY_DAY = intPreferencesKey("second_pay_day")
    val IS_EOM_SECOND = booleanPreferencesKey("is_eom_second")
    val BI_WEEKLY_ANCHOR = longPreferencesKey("bi_weekly_anchor")
    val ADJUST_WEEKENDS = booleanPreferencesKey("adjust_weekends")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val SHOW_PAYDAY_COUNTDOWN = booleanPreferencesKey("show_payday_countdown")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val MONTHLY_BUDGET_CENTAVOS = longPreferencesKey("monthly_budget_centavos")
  }

  val payCycleConfig: Flow<PayCycleConfig> =
    context.dataStore.data.map { prefs ->
      val defaults = PayCycleConfig()
      val typeStr = prefs[Keys.CYCLE_TYPE] ?: defaults.cycleType.name
      val cycleType = PayCycleType.entries.firstOrNull { it.name == typeStr } ?: defaults.cycleType
      PayCycleConfig(
        cycleType = cycleType,
        weeklyPayDayOfWeek = prefs[Keys.WEEKLY_PAY_DAY] ?: defaults.weeklyPayDayOfWeek,
        firstPayDay = prefs[Keys.FIRST_PAY_DAY] ?: defaults.firstPayDay,
        secondPayDay = prefs[Keys.SECOND_PAY_DAY] ?: defaults.secondPayDay,
        isEndOfMonthSecond = prefs[Keys.IS_EOM_SECOND] ?: defaults.isEndOfMonthSecond,
        biWeeklyAnchorMillis = prefs[Keys.BI_WEEKLY_ANCHOR] ?: defaults.biWeeklyAnchorMillis,
        adjustForWeekends = prefs[Keys.ADJUST_WEEKENDS] ?: defaults.adjustForWeekends,
        darkModeEnabled = prefs[Keys.DARK_MODE] ?: defaults.darkModeEnabled,
        onboardingDismissed = prefs[Keys.ONBOARDING_DISMISSED] ?: defaults.onboardingDismissed,
        notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: defaults.notificationsEnabled,
        showPaydayCountdown = prefs[Keys.SHOW_PAYDAY_COUNTDOWN] ?: defaults.showPaydayCountdown,
        reminderHour = prefs[Keys.REMINDER_HOUR] ?: defaults.reminderHour,
        monthlyBudgetCentavos = prefs[Keys.MONTHLY_BUDGET_CENTAVOS] ?: defaults.monthlyBudgetCentavos,
      )
    }

  suspend fun updatePayCycleConfig(config: PayCycleConfig) {
    context.dataStore.edit { prefs ->
      prefs[Keys.CYCLE_TYPE] = config.cycleType.name
      prefs[Keys.WEEKLY_PAY_DAY] = config.weeklyPayDayOfWeek
      prefs[Keys.FIRST_PAY_DAY] = config.firstPayDay.coerceIn(1, 31)
      prefs[Keys.SECOND_PAY_DAY] = config.secondPayDay.coerceIn(1, 31)
      prefs[Keys.IS_EOM_SECOND] = config.isEndOfMonthSecond
      prefs[Keys.BI_WEEKLY_ANCHOR] = config.biWeeklyAnchorMillis
      prefs[Keys.ADJUST_WEEKENDS] = config.adjustForWeekends
      prefs[Keys.DARK_MODE] = config.darkModeEnabled
      prefs[Keys.ONBOARDING_DISMISSED] = config.onboardingDismissed
      prefs[Keys.NOTIFICATIONS_ENABLED] = config.notificationsEnabled
      prefs[Keys.SHOW_PAYDAY_COUNTDOWN] = config.showPaydayCountdown
      prefs[Keys.REMINDER_HOUR] = config.reminderHour.coerceIn(0, 23)
      prefs[Keys.MONTHLY_BUDGET_CENTAVOS] = config.monthlyBudgetCentavos.coerceAtLeast(0L)
    }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setReminderHour(hour: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23) }
  }

  suspend fun setMonthlyBudgetCentavos(amountCentavos: Long) {
    context.dataStore.edit { prefs -> prefs[Keys.MONTHLY_BUDGET_CENTAVOS] = amountCentavos.coerceAtLeast(0L) }
  }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
  }

  suspend fun dismissOnboarding() {
    context.dataStore.edit { prefs -> prefs[Keys.ONBOARDING_DISMISSED] = true }
  }

  suspend fun reopenWelcome() {
    context.dataStore.edit { prefs -> prefs[Keys.ONBOARDING_DISMISSED] = false }
  }
}
