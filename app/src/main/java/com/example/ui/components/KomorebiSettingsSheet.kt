package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.domain.PayCycleConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayCycleSettingsSheet(
  config: PayCycleConfig,
  onDismiss: () -> Unit,
  onSaveConfig: (PayCycleConfig) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onToggleNotifications: (Boolean) -> Unit,
  onOpenWelcomePage: () -> Unit,
  onOpenCategoryManager: () -> Unit,
  onClearLedgerRecords: () -> Unit,
  onResetAllData: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  var darkMode by remember(config.darkModeEnabled) { mutableStateOf(config.darkModeEnabled) }
  var notificationsOn by remember(config.notificationsEnabled) {
    mutableStateOf(config.notificationsEnabled)
  }
  var reminderHour by remember(config.reminderHour) { mutableIntStateOf(config.reminderHour) }
  var quoteIndex by remember { mutableIntStateOf(0) }
  var showStartFreshDialog by remember { mutableStateOf(false) }

  val poeticQuotes = remember {
    listOf(
      "Even small coins, saved like quiet raindrops, gather into gentle rivers.",
      "Sunlight through the leaves reminds us: enough is a peaceful place to rest.",
      "Under a warm paper lantern, every careful step brings tomorrow closer.",
      "A gentle ledger is not about counting less—it is about noticing what brings you peace.",
      "Like a sprout beneath moss, steady patience grows the quietest strength.",
    )
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // 1. Ghibli Atmospheric Sanctuary Header
      val settingsHeaderBrush =
        if (darkMode) {
          Brush.horizontalGradient(listOf(Color(0xFF2D2216), Color(0xFF231D1A), Color(0xFF1A222E)))
        } else {
          Brush.horizontalGradient(listOf(Color(0xFFE1F0DC), Color(0xFFFBF6E6), Color(0xFFDCECF5)))
        }
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = 1.dp,
            color =
              if (darkMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
              else MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(modifier = Modifier.fillMaxWidth().background(settingsHeaderBrush)) {
          MeadowFloatingMotes(isLanternNight = darkMode, modifier = Modifier.matchParentSize())
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            GhibliSpiritMascot(
              isLanternNight = darkMode,
              mood = if (darkMode) PokoMood.COZY_NIGHT else PokoMood.CALM,
              modifier = Modifier.size(38.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Komorebi Settings",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (darkMode) "Lantern Night • Warm twilight calm"
                  else "Meadow Day • Sunlit parchment calm",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // 2. Atmosphere & Alerts Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
          Text(
            text = "Atmosphere & Alerts",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SettingsIconBadge(
              icon = if (darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Lantern Night Theme", style = MaterialTheme.typography.titleSmall)
              Text(
                text = if (darkMode) "Glowing amber lamp & fireflies" else "Sunlit leaves & meadow breeze",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = darkMode,
              onCheckedChange = { enabled ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                darkMode = enabled
                onToggleDarkMode(enabled)
              },
              modifier = Modifier.testTag("settings_lantern_switch"),
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SettingsIconBadge(
              icon = Icons.Rounded.NotificationsActive,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Phone Reminders", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "Bill due dates & gentle check-ins",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = notificationsOn,
              onCheckedChange = { enabled ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                notificationsOn = enabled
                onToggleNotifications(enabled)
              },
              modifier = Modifier.testTag("settings_notifications_switch"),
            )
          }

          AnimatedVisibility(visible = notificationsOn) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ReminderWindowPill(
                label = "Morning • 9 AM",
                icon = Icons.Rounded.WbSunny,
                selected = reminderHour < 17,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  reminderHour = 9
                },
                modifier = Modifier.weight(1f).testTag("reminder_hour_morning"),
              )
              ReminderWindowPill(
                label = "Lantern • 8 PM",
                icon = Icons.Rounded.NightsStay,
                selected = reminderHour >= 17,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  reminderHour = 20
                },
                modifier = Modifier.weight(1f).testTag("reminder_hour_evening"),
              )
            }
          }
        }
      }

      // 3. Sanctuary Tools Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
          Text(
            text = "Sanctuary Tools",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
          )
          SettingsActionRow(
            icon = Icons.Rounded.Category,
            badgeBg = MaterialTheme.colorScheme.secondaryContainer,
            badgeInk = MaterialTheme.colorScheme.onSecondaryContainer,
            title = "Categories",
            subtitle = "Customize spending & income tags",
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onDismiss()
              onOpenCategoryManager()
            },
            testTag = "open_category_manager_button",
          )
          HorizontalDivider(
            modifier = Modifier.padding(horizontal = 14.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
          )
          SettingsActionRow(
            icon = Icons.Rounded.AutoStories,
            badgeBg = MaterialTheme.colorScheme.primaryContainer,
            badgeInk = MaterialTheme.colorScheme.onPrimaryContainer,
            title = "Welcome Story",
            subtitle = "Revisit the 4-chapter Ghibli storybook",
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onDismiss()
              onOpenWelcomePage()
            },
            testTag = "open_welcome_page_button",
          )
          HorizontalDivider(
            modifier = Modifier.padding(horizontal = 14.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
          )
          SettingsActionRow(
            icon = Icons.Rounded.RestartAlt,
            badgeBg = MaterialTheme.colorScheme.errorContainer,
            badgeInk = MaterialTheme.colorScheme.onErrorContainer,
            title = "Start Fresh",
            subtitle = "Clear transaction records or reset all data",
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              showStartFreshDialog = true
            },
            testTag = "open_start_fresh_button",
          )
        }
      }

      // 4. Minimal Quote & Crafted Trademark Card ("Crafted by Lester Bucag")
      DeveloperKeepsakeCard(
        darkMode = darkMode,
        quote = poeticQuotes[quoteIndex],
        onCycleQuote = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          quoteIndex = (quoteIndex + 1) % poeticQuotes.size
        },
      )

      Button(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onSaveConfig(
            config.copy(
              darkModeEnabled = darkMode,
              notificationsEnabled = notificationsOn,
              showPaydayCountdown = false,
              reminderHour = reminderHour,
              onboardingDismissed = true,
            )
          )
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_payday_settings_button"),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Done", style = MaterialTheme.typography.titleMedium)
      }
    }
  }

  if (showStartFreshDialog) {
    AlertDialog(
      onDismissRequest = { showStartFreshDialog = false },
      title = { Text("Start Fresh Records?") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Choose how clean you would like your Komorebi ledger to be:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  showStartFreshDialog = false
                  onClearLedgerRecords()
                  onDismiss()
                }
                .testTag("confirm_clear_records_button"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Clear Transactions Only",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  "Deletes all logged transactions and resets wallet & goal balances to ₱0. Keeps your wallets, goals, and categories.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.40f)),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  showStartFreshDialog = false
                  onResetAllData()
                  onDismiss()
                }
                .testTag("confirm_reset_all_button"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Full Sanctuary Reset",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
              )
              Text(
                text =
                  "Clears all transactions, wallets, goals, and schedules back to a single clean Cash on Hand wallet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(
          onClick = { showStartFreshDialog = false },
          modifier = Modifier.testTag("cancel_start_fresh_button"),
        ) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun DeveloperKeepsakeCard(
  darkMode: Boolean,
  quote: String,
  onCycleQuote: () -> Unit,
) {
  val cardBrush =
    if (darkMode) {
      Brush.horizontalGradient(
        listOf(Color(0xFF282116), Color(0xFF1F231E), Color(0xFF1C232C))
      )
    } else {
      Brush.horizontalGradient(
        listOf(Color(0xFFE7F3E2), Color(0xFFFCF7E8), Color(0xFFE5F2F8))
      )
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (darkMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onCycleQuote)
        .testTag("settings_poetic_tribute_card"),
  ) {
    Box(modifier = Modifier.fillMaxWidth().background(cardBrush)) {
      MeadowFloatingMotes(isLanternNight = darkMode, modifier = Modifier.matchParentSize())
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Minimal Ghibli Quote
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.FormatQuote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          AnimatedContent(
            targetState = quote,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "poetic_quote_anim",
            modifier = Modifier.weight(1f),
          ) { currentQuote ->
            Text(
              text = "“$currentQuote”",
              style = MaterialTheme.typography.bodySmall,
              fontStyle = FontStyle.Italic,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        // Minimal Trademark Signature Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Spa,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text =
                buildAnnotatedString {
                  withStyle(
                    SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                  ) {
                    append("Crafted by ")
                  }
                  withStyle(
                    SpanStyle(
                      color = MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.SemiBold,
                    )
                  ) {
                    append("Lester Bucag")
                  }
                },
              style = MaterialTheme.typography.labelMedium,
            )
          }
          Text(
            text = "Komorebi™",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ReminderWindowPill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color =
      if (selected) MaterialTheme.colorScheme.secondaryContainer
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
      else null,
    modifier = modifier.heightIn(min = 34.dp).clip(RoundedCornerShape(50)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (selected) MaterialTheme.colorScheme.onSecondaryContainer
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(14.dp),
      )
      Spacer(Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onSecondaryContainer
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SettingsIconBadge(
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
) {
  Box(
    modifier = Modifier.size(34.dp).clip(CircleShape).background(containerColor),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  badgeBg: Color,
  badgeInk: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 9.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    SettingsIconBadge(icon = icon, containerColor = badgeBg, contentColor = badgeInk)
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
