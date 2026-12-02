package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Bill
import com.example.data.model.BillKind
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.ui.BudgetUiState

@Composable
fun MeadowHeroSanctuaryCard(
  uiState: BudgetUiState,
  lastSalaryTx: LedgerTransaction?,
  isLanternNight: Boolean,
  onOpenPaydaySettings: () -> Unit,
  onDepositClick: () -> Unit,
  onOpenWallets: () -> Unit,
  onOpenBills: () -> Unit,
) {
  val billsDue = uiState.upcomingBillsBeforePaydayCentavos
  val monthlyCap = uiState.payCycleConfig.monthlyBudgetCentavos
  val monthSpent = uiState.analyticsSnapshot.thisMonthExpenseCentavos

  BreathingContainer {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      border =
        BorderStroke(
          width = 1.dp,
          color =
            if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
        ),
      shadowElevation = if (isLanternNight) 6.dp else 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
          Crossfade(
            targetState = isLanternNight,
            animationSpec = tween(420),
            label = "home_banner_crossfade",
          ) { night ->
            Image(
              painter =
                painterResource(
                  id = if (night) R.drawable.img_lantern_banner else R.drawable.img_meadow_banner
                ),
              contentDescription =
                if (night) "Warm glowing Ghibli lantern night cottage illustration"
                else "Sunlit Ghibli watercolor meadow illustration",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter)
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Transparent, MaterialTheme.colorScheme.surface)
                  )
                )
          )
          MeadowFloatingMotes(
            isLanternNight = isLanternNight,
            modifier = Modifier.fillMaxSize(),
          )

          // Top-right Payday countdown / Salary pill (only when enabled or logged)
          if (uiState.payCycleConfig.showPaydayCountdown || lastSalaryTx != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier =
                Modifier.align(Alignment.TopEnd)
                  .padding(10.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable {
                    if (uiState.payCycleConfig.showPaydayCountdown) onOpenPaydaySettings()
                    else onDepositClick()
                  }
                  .testTag("payday_countdown_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarMonth,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text =
                    when {
                      uiState.payCycleConfig.showPaydayCountdown &&
                        uiState.payCycleWindow.daysUntilNextPayday == 0 -> "Payday Today!"
                      uiState.payCycleConfig.showPaydayCountdown ->
                        "${uiState.payCycleWindow.daysUntilNextPayday}d to ${uiState.payCycleWindow.nextPaydayLabel}"
                      else ->
                        "Salary • ${PayCycleCalculator.formatShortDate(lastSalaryTx!!.timestampMillis)}"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 0.dp, bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Total Balance",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text =
                "Cash ${CurrencyFormatter.formatPesoCompact(uiState.cashBalanceCentavos)} • Cards ${CurrencyFormatter.formatPesoCompact(uiState.bankCardsBalanceCentavos)}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .clickable { onOpenWallets() }
                  .padding(horizontal = 4.dp, vertical = 2.dp),
            )
          }

          AnimatedPesoText(
            targetCentavos = uiState.totalLiquidBalanceCentavos,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("hero_total_balance"),
          )

          if (monthlyCap > 0L) {
            val budgetFrac = (monthSpent.toFloat() / monthlyCap.toFloat()).coerceIn(0f, 1f)
            val isOver = monthSpent > monthlyCap
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Monthly Guide",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text =
                    "${CurrencyFormatter.formatPesoCompact(monthSpent)} / ${CurrencyFormatter.formatPesoCompact(monthlyCap)}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
              }
              LinearProgressIndicator(
                progress = { budgetFrac },
                color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
              )
            }
          }

          // Calm 2-pill spending pulse row: Spent Today & This Month
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HeroCalmMetricChip(
              label = "Spent Today",
              value = CurrencyFormatter.formatPeso(uiState.todayExpenseCentavos),
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1f).testTag("hero_spent_today_chip"),
            )
            HeroCalmMetricChip(
              label = "This Month",
              value = CurrencyFormatter.formatPeso(uiState.thisMonthExpenseCentavos),
              containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.weight(1f).testTag("hero_spent_month_chip"),
            )
          }

          if (billsDue > 0L) {
            HeroCalmMetricChip(
              label = "Bills due before payday",
              value = CurrencyFormatter.formatPeso(billsDue),
              containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onOpenBills() }
                  .testTag("hero_bills_due_chip"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroCalmMetricChip(
  label: String,
  value: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = contentColor.copy(alpha = 0.82f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun MeadowActionHearth(
  isLanternNight: Boolean,
  hasUrgentBills: Boolean,
  onDepositClick: () -> Unit,
  onExpenseClick: () -> Unit,
  onTransferClick: () -> Unit,
  onAddBillClick: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      HearthActionTile(
        label = "Add",
        icon = Icons.Rounded.Add,
        washColor = if (isLanternNight) Color(0xFF282115) else Color(0xFFEAF4E8),
        medallionColor = if (isLanternNight) Color(0xFFEBB45E) else Color(0xFF477851),
        iconTint = if (isLanternNight) Color(0xFF261806) else Color(0xFFFFFEFA),
        labelColor = MaterialTheme.colorScheme.onSurface,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onDepositClick()
        },
        modifier = Modifier.weight(1f).bouncyPressScale().testTag("quick_deposit_button"),
      )

      HearthActionTile(
        label = "Spend",
        icon = Icons.Rounded.Remove,
        washColor = if (isLanternNight) Color(0xFF2B1A1D) else Color(0xFFF9ECEB),
        medallionColor = if (isLanternNight) Color(0xFFBA6873) else Color(0xFFC0646F),
        iconTint = Color(0xFFFFFEFA),
        labelColor = MaterialTheme.colorScheme.onSurface,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onExpenseClick()
        },
        modifier = Modifier.weight(1f).bouncyPressScale().testTag("quick_expense_button"),
      )

      HearthActionTile(
        label = "Transfer",
        icon = Icons.Rounded.SwapHoriz,
        washColor = if (isLanternNight) Color(0xFF192833) else Color(0xFFE6F1F8),
        medallionColor = if (isLanternNight) Color(0xFF5D9CC1) else Color(0xFF3E779A),
        iconTint = Color(0xFFFFFEFA),
        labelColor = MaterialTheme.colorScheme.onSurface,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onTransferClick()
        },
        modifier = Modifier.weight(1f).bouncyPressScale().testTag("quick_transfer_button"),
      )

      HearthActionTile(
        label = "Bills",
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        washColor = if (isLanternNight) Color(0xFF282217) else Color(0xFFFCF4E1),
        medallionColor = if (isLanternNight) Color(0xFFD69F4C) else Color(0xFFC4862D),
        iconTint = Color(0xFFFFFEFA),
        labelColor = MaterialTheme.colorScheme.onSurface,
        showBadgeDot = hasUrgentBills,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onAddBillClick()
        },
        modifier = Modifier.weight(1f).bouncyPressScale().testTag("quick_bills_button"),
      )
    }
  }
}

@Composable
private fun HearthActionTile(
  label: String,
  icon: ImageVector,
  washColor: Color,
  medallionColor: Color,
  iconTint: Color,
  labelColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  showBadgeDot: Boolean = false,
) {
  Box(
    modifier =
      modifier
        .height(68.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(washColor.copy(alpha = 0.85f))
        .clickable(onClick = onClick),
  ) {
    if (showBadgeDot) {
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(7.dp)
            .size(7.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.error)
      )
    }
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 7.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier.size(31.dp).clip(CircleShape).background(medallionColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(17.dp),
        )
      }
      Spacer(Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = labelColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun HomePlantFirstGoalCard(
  isLanternNight: Boolean,
  onPlantGoal: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .clickable { onPlantGoal() }
        .testTag("home_plant_goal_card"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GhibliGoalPlantTerrarium(
        progress = 0.78f,
        swatch = PastelColorKey.BUTTERCREAM.toSwatch(),
        species = GoalPlantSpecies.SUNFLOWER,
        isLanternNight = isLanternNight,
        width = 56.dp,
        height = 66.dp,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Plant a Savings Goal",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Grow a sunflower, sakura tree, lotus, or more as you save.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      FilledTonalButton(
        onClick = onPlantGoal,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.testTag("home_plant_goal_button"),
      ) {
        Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text("Plant")
      }
    }
  }
}

@Composable
fun HomeGoalsGardenStrip(
  goals: List<SavingsGoal>,
  isLanternNight: Boolean,
  onOpenGoals: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionHeading(
        title = "Savings Garden",
        subtitle = if (goals.size == 1) "1 plant growing" else "${goals.size} plants growing",
      )
      TextButton(
        onClick = onOpenGoals,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.testTag("home_open_garden_button"),
      ) {
        Text("View Garden")
      }
    }

    when (goals.size) {
      1 -> {
        val goal = goals.first()
        val swatch = goal.pastelColorKey.toPastelColorKey().toSwatch()
        val progress =
          if (goal.targetAmountCentavos > 0L)
            (goal.currentSavedCentavos.toFloat() / goal.targetAmountCentavos.toFloat()).coerceIn(0f, 1f)
          else 0f
        val species = goal.iconKey.toGoalPlantSpecies()
        val stage = goalPlantStage(progress)
        val isFullBloom = progress >= 1f

        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = if (isFullBloom) 1.3.dp else 1.dp,
              color =
                if (isFullBloom) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
            ),
          shadowElevation = if (isLanternNight) 4.dp else 1.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenGoals()
              }
              .testTag("home_goal_card_${goal.id}"),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      swatch.pillBg.copy(alpha = if (isLanternNight) 0.14f else 0.36f),
                      MaterialTheme.colorScheme.surface,
                    )
                  )
                )
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              GhibliGoalPlantTerrarium(
                progress = progress,
                swatch = swatch,
                species = species,
                isLanternNight = isLanternNight,
                width = 72.dp,
                height = 84.dp,
              )

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                  )
                  Surface(
                    shape = RoundedCornerShape(50),
                    color =
                      if (isFullBloom) MaterialTheme.colorScheme.primaryContainer
                      else swatch.pillBg,
                  ) {
                    Text(
                      text = stage.label,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (isFullBloom) MaterialTheme.colorScheme.onPrimaryContainer
                        else swatch.pillInk,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }

                Text(
                  text =
                    "${CurrencyFormatter.formatPesoCompact(goal.currentSavedCentavos)} / ${CurrencyFormatter.formatPesoCompact(goal.targetAmountCentavos)} • ${(progress * 100).toInt()}%",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                LinearProgressIndicator(
                  progress = { progress },
                  color = if (isFullBloom) MaterialTheme.colorScheme.primary else swatch.chartFill,
                  trackColor = swatch.pillBg,
                  modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                )

                Text(
                  text =
                    if (isFullBloom) "${species.displayName} • In full bloom!"
                    else "${species.displayName} • Nurture in Goals",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      2 -> {
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          goals.forEach { goal ->
            HomeCompactGardenCard(
              goal = goal,
              isLanternNight = isLanternNight,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenGoals()
              },
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
      }

      else -> {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          goals.forEach { goal ->
            HomeCompactGardenCard(
              goal = goal,
              isLanternNight = isLanternNight,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenGoals()
              },
              modifier = Modifier.width(214.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HomeCompactGardenCard(
  goal: SavingsGoal,
  isLanternNight: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val swatch = goal.pastelColorKey.toPastelColorKey().toSwatch()
  val progress =
    if (goal.targetAmountCentavos > 0L)
      (goal.currentSavedCentavos.toFloat() / goal.targetAmountCentavos.toFloat()).coerceIn(0f, 1f)
    else 0f
  val species = goal.iconKey.toGoalPlantSpecies()
  val stage = goalPlantStage(progress)
  val isFullBloom = progress >= 1f

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (isFullBloom) 1.3.dp else 1.dp,
        color =
          if (isFullBloom) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
      ),
    modifier = modifier.clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick).testTag("home_goal_card_${goal.id}"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                swatch.pillBg.copy(alpha = if (isLanternNight) 0.12f else 0.30f),
                MaterialTheme.colorScheme.surface,
              )
            )
          )
          .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        GhibliGoalPlantTerrarium(
          progress = progress,
          swatch = swatch,
          species = species,
          isLanternNight = isLanternNight,
          width = 56.dp,
          height = 64.dp,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = if (isFullBloom) MaterialTheme.colorScheme.primaryContainer else swatch.pillBg,
        ) {
          Text(
            text = stage.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isFullBloom) MaterialTheme.colorScheme.onPrimaryContainer else swatch.pillInk,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = goal.name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            "${CurrencyFormatter.formatPesoCompact(goal.currentSavedCentavos)} / ${CurrencyFormatter.formatPesoCompact(goal.targetAmountCentavos)}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        LinearProgressIndicator(
          progress = { progress },
          color = if (isFullBloom) MaterialTheme.colorScheme.primary else swatch.chartFill,
          trackColor = swatch.pillBg,
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
        )
      }
    }
  }
}

@Composable
fun PendingRecurringBanner(
  rules: List<RecurringRule>,
  onPost: (Long) -> Unit,
  onSkip: (Long) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.tertiaryContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.NotificationsActive,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Due Today (${rules.size})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
      rules.forEach { rule ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(rule.title, style = MaterialTheme.typography.titleSmall)
              Text(
                text = CurrencyFormatter.formatPeso(rule.amountCentavos),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            TextButton(onClick = { onSkip(rule.id) }) { Text("Skip") }
            Button(
              onClick = { onPost(rule.id) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("post_due_rule_${rule.id}"),
            ) {
              Text("Post")
            }
          }
        }
      }
    }
  }
}

@Composable
fun UpcomingBillsSpotlightCard(
  bills: List<Bill>,
  onPayBill: (Bill) -> Unit,
  onSeeAll: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("home_upcoming_bills_card"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Upcoming Bills (${bills.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        TextButton(onClick = onSeeAll, modifier = Modifier.testTag("home_see_all_bills_button")) {
          Text("See all")
        }
      }

      bills.take(3).forEach { bill ->
        val swatch = bill.pastelColorKey.toPastelColorKey().toSwatch()
        val days = PayCycleCalculator.daysUntilDue(bill.nextDueDateMillis)
        val dueLabel =
          when {
            days < 0 -> "Overdue ${-days}d"
            days == 0 -> "Due Today"
            days == 1 -> "Tomorrow"
            else -> "In ${days}d"
          }
        val installmentSuffix =
          if (bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null) {
            " • ${bill.paidInstallments}/${bill.totalInstallments}"
          } else {
            ""
          }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(swatch.pillBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = bill.iconKey.toIconKey().vector,
                contentDescription = null,
                tint = swatch.pillInk,
                modifier = Modifier.size(18.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = bill.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "$dueLabel • ${if (bill.isVariableAmount) "~" else ""}${CurrencyFormatter.formatPeso(bill.amountCentavos)}$installmentSuffix",
                style = MaterialTheme.typography.bodySmall,
                color = if (days < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            FilledTonalButton(
              onClick = { onPayBill(bill) },
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("home_pay_bill_${bill.id}"),
            ) {
              Text("Pay")
            }
          }
        }
      }
    }
  }
}

@Composable
fun HomeEmptyLedgerCard(
  isLanternNight: Boolean,
  hasActiveFilters: Boolean,
  onClearFilters: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("home_empty_state_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(62.dp)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                listOf(
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isLanternNight) 0.55f else 0.85f),
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f),
                )
              )
            ),
        contentAlignment = Alignment.Center,
      ) {
        GhibliSpiritMascot(
          isLanternNight = isLanternNight,
          mood = if (isLanternNight) PokoMood.COZY_NIGHT else PokoMood.CALM,
          modifier = Modifier.size(48.dp),
        )
      }
      Text(
        text =
          when {
            hasActiveFilters -> "No matching entries found"
            isLanternNight -> "Warm lantern stillness"
            else -> "Your meadow ledger is calm"
          },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          if (hasActiveFilters) "Try clearing your search or wallet filters."
          else "Tap Add or Spend above whenever you're ready.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (hasActiveFilters) {
        TextButton(onClick = onClearFilters) {
          Text("Clear filters")
        }
      }
    }
  }
}
