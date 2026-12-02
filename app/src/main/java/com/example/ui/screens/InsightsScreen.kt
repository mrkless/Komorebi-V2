package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AnalyticsPeriod
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.ui.BudgetUiState
import com.example.ui.components.GhibliCashflowBarChart
import com.example.ui.components.GhibliDailyRhythmChart
import com.example.ui.components.GhibliDonutChart
import com.example.ui.components.GhibliSpiritMascot
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.PokoMood
import com.example.ui.components.SectionHeading
import com.example.ui.components.StaggeredEntrance

@Composable
fun InsightsScreen(
  uiState: BudgetUiState,
  onPeriodChange: (AnalyticsPeriod) -> Unit,
  onCardFilterChange: (Long?) -> Unit,
  onSetMonthlyBudget: (Long) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var selectedSliceIndex by remember(uiState.analyticsPeriod, uiState.analyticsCardId) {
    mutableStateOf<Int?>(null)
  }
  var showBudgetDialog by remember { mutableStateOf(false) }

  val snapshot = uiState.analyticsSnapshot
  val isLanternNight = uiState.payCycleConfig.darkModeEnabled
  val monthlyBudgetCentavos = uiState.payCycleConfig.monthlyBudgetCentavos
  val haptics = LocalHapticFeedback.current

  val pokoMood =
    when {
      snapshot.totalIncomeCentavos == 0L && snapshot.totalExpenseCentavos == 0L ->
        if (isLanternNight) PokoMood.COZY_NIGHT else PokoMood.CALM
      snapshot.savingsRatePercent >= 20 || snapshot.netCashflowCentavos > 0L -> PokoMood.HAPPY
      else -> if (isLanternNight) PokoMood.COZY_NIGHT else PokoMood.CALM
    }

  val heroHeadline =
    when {
      snapshot.totalIncomeCentavos == 0L && snapshot.totalExpenseCentavos == 0L ->
        "Quiet waters — ready for your first entry"
      snapshot.savingsRatePercent >= 30 -> "Lush harvest across your meadow"
      snapshot.netCashflowCentavos > 0L -> "Gentle surplus kept safe this period"
      snapshot.totalExpenseCentavos > snapshot.totalIncomeCentavos && snapshot.totalIncomeCentavos > 0L ->
        "A mindful moment to pause & balance"
      else -> "Your spending rhythm at a glance"
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeading(
          title = if (isLanternNight) "Lantern Insights" else "Meadow Insights",
          subtitle = "Income, rhythm & mindful spending",
        )
      }

      // 1. Ghibli Insights Hero Card
      item {
        val heroBrush =
          if (isLanternNight) {
            Brush.verticalGradient(listOf(Color(0xFF2D2216), Color(0xFF221C18), Color(0xFF1A2029)))
          } else {
            Brush.verticalGradient(listOf(Color(0xFFE0F0DA), Color(0xFFFBF6E8), Color(0xFFE5EFF6)))
          }
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = 1.2.dp,
              color =
                if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outlineVariant,
            ),
          shadowElevation = if (isLanternNight) 6.dp else 2.dp,
          modifier = Modifier.fillMaxWidth().testTag("insights_hero_card"),
        ) {
          Box(modifier = Modifier.fillMaxWidth().background(heroBrush)) {
            MeadowFloatingMotes(isLanternNight = isLanternNight, modifier = Modifier.matchParentSize())
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                GhibliSpiritMascot(
                  isLanternNight = isLanternNight,
                  isExcited = pokoMood == PokoMood.HAPPY,
                  mood = pokoMood,
                  modifier = Modifier.size(46.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = uiState.analyticsPeriod.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = heroHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                snapshot.expenseDeltaPercent?.let { delta ->
                  val isLower = delta <= 0
                  Surface(
                    shape = RoundedCornerShape(50),
                    color =
                      if (isLower) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.tertiaryContainer,
                  ) {
                    Text(
                      text = if (delta > 0) "+$delta% spend" else "$delta% spend",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (isLower) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                MiniInsightStat(
                  label = "Income",
                  value = CurrencyFormatter.formatPesoCompact(snapshot.totalIncomeCentavos),
                  valueColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.weight(1f),
                )
                MiniInsightStat(
                  label = "Spent",
                  value = CurrencyFormatter.formatPesoCompact(snapshot.totalExpenseCentavos),
                  valueColor = MaterialTheme.colorScheme.error,
                  modifier = Modifier.weight(1f),
                )
                MiniInsightStat(
                  label = "Saved",
                  value = "${snapshot.savingsRatePercent}%",
                  valueColor = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.weight(0.75f),
                )
              }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isLanternNight) 0.72f else 0.85f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Net Cashflow",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = CurrencyFormatter.formatPeso(snapshot.netCashflowCentavos, includeSign = true),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (snapshot.netCashflowCentavos >= 0L) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }

      // 2. Period & Optional Wallet Filter Chips
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AnalyticsPeriod.entries.forEach { period ->
              FilterChip(
                selected = uiState.analyticsPeriod == period,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onPeriodChange(period)
                },
                label = { Text(period.label) },
                modifier = Modifier.testTag("analytics_period_${period.name.lowercase()}"),
              )
            }
          }
          if (uiState.cards.size > 1) {
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = uiState.analyticsCardId == null,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onCardFilterChange(null)
                },
                label = { Text("All Wallets") },
              )
              uiState.cards.forEach { card ->
                FilterChip(
                  selected = uiState.analyticsCardId == card.id,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCardFilterChange(if (uiState.analyticsCardId == card.id) null else card.id)
                  },
                  label = { Text(card.name) },
                )
              }
            }
          }
        }
      }

      // 3. Cozy Monthly Budget Guide Card
      item {
        CozyMonthlyBudgetCard(
          spentThisMonthCentavos = snapshot.thisMonthExpenseCentavos,
          monthlyBudgetCentavos = monthlyBudgetCentavos,
          isLanternNight = isLanternNight,
          onEditClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            showBudgetDialog = true
          },
        )
      }

      // 4. Interactive Spending Breakdown Card + Proportional Category Rows
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Spending Breakdown", style = MaterialTheme.typography.titleMedium)
              if (snapshot.categorySlices.isNotEmpty()) {
                Text(
                  text = "Tap slice",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            GhibliDonutChart(
              slices = snapshot.categorySlices,
              totalExpenseCentavos = snapshot.totalExpenseCentavos,
              selectedIndex = selectedSliceIndex,
              onSelectSlice = { idx ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedSliceIndex = idx
              },
            )

            Surface(
              shape = RoundedCornerShape(16.dp),
              color =
                if (isLanternNight) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GhibliSpiritMascot(
                  isLanternNight = isLanternNight,
                  mood = pokoMood,
                  modifier = Modifier.size(34.dp),
                )
                val insightCopy =
                  snapshot.topCategory?.let { top ->
                    "Most coins went to ${top.categoryName} (${top.sharePercent.toInt()}%) • ${snapshot.savingsRatePercent}% kept safe."
                  }
                    ?: "Your spending meadow is quiet right now — log an entry on Meadow to watch patterns bloom."
                Text(
                  text = insightCopy,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      if (snapshot.categorySlices.isNotEmpty()) {
        itemsIndexed(snapshot.categorySlices) { index, slice ->
          val swatch = slice.pastelColorKey.toPastelColorKey().toSwatch()
          val isSelected = selectedSliceIndex == index
          val rowBg =
            when {
              isSelected && isLanternNight -> lerp(swatch.pillBg, Color(0xFF2B221A), 0.35f)
              isSelected -> swatch.pillBg.copy(alpha = 0.72f)
              else -> MaterialTheme.colorScheme.surface
            }
          val badgeBg =
            if (isLanternNight) lerp(swatch.pillBg, Color(0xFF2B221A), 0.24f) else swatch.pillBg
          val barRatio = (slice.sharePercent / 100f).coerceIn(0.03f, 1f)

          StaggeredEntrance(index = index) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = rowBg,
              border =
                BorderStroke(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedSliceIndex = if (isSelected) null else index
                  },
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(badgeBg),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = slice.iconKey.toIconKey().vector,
                      contentDescription = null,
                      tint = swatch.pillInk,
                      modifier = Modifier.size(17.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = slice.categoryName,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${slice.transactionCount} entry(ies) • ${slice.sharePercent.toInt()}%",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = CurrencyFormatter.formatPeso(slice.amountCentavos),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                }

                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(6.dp)
                      .clip(RoundedCornerShape(50))
                      .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxWidth(barRatio)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(swatch.chartFill),
                  )
                }
              }
            }
          }
        }
      }

      // 5. This Week's 7-Day Daily Rhythm
      item {
        GhibliDailyRhythmChart(
          points = snapshot.dailySpendBars,
          calmDaysCount = snapshot.calmDaysInWeekCount,
        )
      }

      // 6. Quiet Highlights Strip (Fixed Bills vs Everyday & Peak/Pace)
      if (snapshot.totalExpenseCentavos > 0L || snapshot.totalGoalSavedCentavos > 0L) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HighlightMetricCard(
              title = "Fixed vs Everyday",
              primaryValue = CurrencyFormatter.formatPesoCompact(snapshot.recurringExpenseCentavos),
              primaryLabel = "scheduled bills",
              secondaryLine =
                "${CurrencyFormatter.formatPesoCompact(snapshot.discretionaryExpenseCentavos)} everyday",
              modifier = Modifier.weight(1f),
            )
            HighlightMetricCard(
              title = "Pace & Peak",
              primaryValue = "${CurrencyFormatter.formatPesoCompact(snapshot.dailyBurnRateCentavos)}/day",
              primaryLabel = "daily pace",
              secondaryLine =
                snapshot.biggestExpenseLabel?.let { label ->
                  "Peak: ${CurrencyFormatter.formatPesoCompact(snapshot.biggestExpenseAmountCentavos)} ($label)"
                } ?: "${CurrencyFormatter.formatPesoCompact(snapshot.totalGoalSavedCentavos)} to goals",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // 7. 6-Month Cashflow Rhythm Bar Chart
      item {
        GhibliCashflowBarChart(bars = snapshot.periodBars)
      }
    }
  }

  if (showBudgetDialog) {
    MonthlyBudgetGuideDialog(
      currentCentavos = monthlyBudgetCentavos,
      onDismiss = { showBudgetDialog = false },
      onSave = { newCap ->
        onSetMonthlyBudget(newCap)
        showBudgetDialog = false
      },
    )
  }
}

@Composable
private fun CozyMonthlyBudgetCard(
  spentThisMonthCentavos: Long,
  monthlyBudgetCentavos: Long,
  isLanternNight: Boolean,
  onEditClick: () -> Unit,
) {
  val hasGuide = monthlyBudgetCentavos > 0L
  val rawRatio =
    if (hasGuide) (spentThisMonthCentavos.toFloat() / monthlyBudgetCentavos.toFloat())
    else 0f
  val animatedRatio by
    animateFloatAsState(
      targetValue = rawRatio.coerceIn(0f, 1f),
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "budget_guide_progress",
    )

  val isOverGuide = hasGuide && spentThisMonthCentavos > monthlyBudgetCentavos
  val isClose = hasGuide && !isOverGuide && rawRatio >= 0.8f
  val fillColor =
    when {
      isOverGuide -> if (isLanternNight) Color(0xFFE09A6A) else Color(0xFFC97B53)
      isClose -> if (isLanternNight) Color(0xFFF5BA62) else Color(0xFFD69E3B)
      else -> MaterialTheme.colorScheme.primary
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("cozy_monthly_budget_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (hasGuide) Icons.Rounded.Spa else Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
          }
          Column {
            Text("Cozy Monthly Guide", style = MaterialTheme.typography.titleSmall)
            Text(
              text =
                if (hasGuide)
                  "${CurrencyFormatter.formatPesoCompact(spentThisMonthCentavos)} of ${CurrencyFormatter.formatPesoCompact(monthlyBudgetCentavos)} this month"
                else "Set an optional soft monthly spending guide",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        TextButton(
          onClick = onEditClick,
          modifier = Modifier.testTag("edit_monthly_budget_button"),
        ) {
          Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text(if (hasGuide) "Edit" else "Set")
        }
      }

      if (hasGuide) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(50))
              .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(animatedRatio)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(fillColor),
          )
        }
        val remaining = (monthlyBudgetCentavos - spentThisMonthCentavos).coerceAtLeast(0L)
        val over = (spentThisMonthCentavos - monthlyBudgetCentavos).coerceAtLeast(0L)
        Text(
          text =
            when {
              isOverGuide ->
                "A gentle ${(rawRatio * 100).toInt()}% • ${CurrencyFormatter.formatPesoCompact(over)} past your soft guide."
              isClose ->
                "${(rawRatio * 100).toInt()}% used • ${CurrencyFormatter.formatPesoCompact(remaining)} left for a cozy month."
              else ->
                "${(rawRatio * 100).toInt()}% used • ${CurrencyFormatter.formatPesoCompact(remaining)} breathing room left."
            },
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun MonthlyBudgetGuideDialog(
  currentCentavos: Long,
  onDismiss: () -> Unit,
  onSave: (Long) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var inputText by remember {
    mutableStateOf(
      if (currentCentavos > 0L) CurrencyFormatter.formatCentavosToInput(currentCentavos)
      else ""
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Cozy Monthly Guide", style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "A gentle monthly spending pace to keep watch with Poko—never locks your cards.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          label = { Text("Monthly Target (₱)") },
          placeholder = { Text("e.g. 20000") },
          prefix = { Text("₱ ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("monthly_budget_dialog_input"),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("10000" to "₱10k", "15000" to "₱15k", "25000" to "₱25k", "40000" to "₱40k").forEach { (raw, label) ->
            FilterChip(
              selected = inputText == raw,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                inputText = raw
              },
              label = { Text(label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          val parsed =
            if (inputText.isBlank()) 0L
            else (CurrencyFormatter.parsePesoToCentavos(inputText) ?: 0L)
          onSave(parsed)
        },
        modifier = Modifier.testTag("save_monthly_budget_button"),
      ) {
        Text("Save Guide")
      }
    },
    dismissButton = {
      Row {
        if (currentCentavos > 0L) {
          TextButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onSave(0L)
            },
          ) {
            Text("Clear")
          }
        }
        TextButton(onClick = onDismiss) { Text("Cancel") }
      }
    },
  )
}

@Composable
private fun HighlightMetricCard(
  title: String,
  primaryValue: String,
  primaryLabel: String,
  secondaryLine: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = primaryValue,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = primaryLabel,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = secondaryLine,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MiniInsightStat(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = valueColor,
      maxLines = 1,
    )
  }
}
