package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object BudgetNotificationManager {
  const val CHANNEL_ID = "komorebi_reminders"
  private const val CHANNEL_NAME = "Payday & Bill Reminders"
  private const val CHANNEL_DESC = "Notifications for upcoming paydays, due bills, and savings milestones."
  private const val DAILY_ALARM_REQUEST_CODE = 4201

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
            description = CHANNEL_DESC
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun sendNotification(
    context: Context,
    notificationId: Int,
    title: String,
    message: String,
  ): Boolean {
    if (!hasNotificationPermission(context)) return false
    ensureChannel(context)

    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notif_leaf)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    return try {
      NotificationManagerCompat.from(context).notify(notificationId, notification)
      true
    } catch (_: SecurityException) {
      false
    }
  }

  fun scheduleDailyReminder(context: Context, reminderHour: Int = 20) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, BudgetReminderReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        DAILY_ALARM_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val triggerCal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, reminderHour.coerceIn(0, 23))
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
          add(Calendar.DAY_OF_MONTH, 1)
        }
      }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      triggerCal.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  fun cancelDailyReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, BudgetReminderReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        DAILY_ALARM_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
  }
}

class BudgetReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = PreferencesRepository(context)
        val config = prefs.payCycleConfig.first()
        if (!config.notificationsEnabled) return@launch

        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
          BudgetNotificationManager.scheduleDailyReminder(context, config.reminderHour)
          return@launch
        }

        val now = System.currentTimeMillis()
        val window = PayCycleCalculator.computeCurrentWindow(config, now)
        val db = AppDatabase.getInstance(context)
        val dueRules = db.recurringRuleDao().getDueActiveRules(PayCycleCalculator.endOfDay(now))
        val upcomingBills = db.billDao().getUpcomingBills()
        val billsToRemind =
          upcomingBills.filter { bill ->
            val daysUntil = PayCycleCalculator.daysUntilDue(bill.nextDueDateMillis, now)
            daysUntil <= bill.remindDaysBefore
          }

        if (billsToRemind.isNotEmpty()) {
          val totalDue = billsToRemind.sumOf { it.amountCentavos }
          val firstBill = billsToRemind.first()
          val firstDays = PayCycleCalculator.daysUntilDue(firstBill.nextDueDateMillis, now)
          val title =
            when {
              firstDays < 0 && billsToRemind.size == 1 -> "${firstBill.title} is Overdue"
              firstDays == 0 && billsToRemind.size == 1 -> "${firstBill.title} Due Today"
              billsToRemind.size == 1 -> "${firstBill.title} Due in ${firstDays}d"
              else -> "${billsToRemind.size} Bills Need Attention"
            }
          BudgetNotificationManager.sendNotification(
            context = context,
            notificationId = 1005,
            title = title,
            message =
              "Total ${CurrencyFormatter.formatPeso(totalDue)} upcoming (${firstBill.title}). Tap to review or pay.",
          )
        } else if (dueRules.isNotEmpty()) {
          val totalDue = dueRules.sumOf { it.amountCentavos }
          BudgetNotificationManager.sendNotification(
            context = context,
            notificationId = 1001,
            title = "${dueRules.size} Scheduled Item(s) Due Today",
            message =
              "Total ${CurrencyFormatter.formatPeso(totalDue)} waiting in Komorebi (${dueRules.first().title}).",
          )
        } else if (config.showPaydayCountdown && window.daysUntilNextPayday == 0) {
          BudgetNotificationManager.sendNotification(
            context = context,
            notificationId = 1002,
            title = "Happy Payday!",
            message = "Today is ${window.nextPaydayLabel}. Tap to log your salary pay and split to savings goals.",
          )
        } else if (config.showPaydayCountdown && window.daysUntilNextPayday == 1) {
          BudgetNotificationManager.sendNotification(
            context = context,
            notificationId = 1003,
            title = "Payday Tomorrow",
            message = "${window.nextPaydayLabel} is 1 day away. Check your Safe-to-Spend balance.",
          )
        } else {
          val cards = db.bankCardDao().observeActiveCards().first()
          val totalLiquid = cards.sumOf { it.balanceCentavos }
          val isEvening = config.reminderHour >= 17
          val title =
            if (isEvening) "Lantern Evening Check-in"
            else "Morning Meadow Check-in"
          val message =
            if (isEvening) {
              "Winding down for tonight? Balance: ${CurrencyFormatter.formatPeso(totalLiquid)}. Tap to log today's moments."
            } else {
              "Fresh start today — ${CurrencyFormatter.formatPeso(totalLiquid)} ready across your wallets."
            }
          BudgetNotificationManager.sendNotification(
            context = context,
            notificationId = 1004,
            title = title,
            message = message,
          )
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
