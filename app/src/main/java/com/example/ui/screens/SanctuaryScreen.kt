package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SavingsGoal
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.ui.BudgetUiState
import com.example.ui.components.AnimatedPesoText
import com.example.ui.components.BreathingContainer
import com.example.ui.components.GhibliGoalPlantTerrarium
import com.example.ui.components.GoalPlantStage
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.SectionHeading
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.goalPlantStage
import com.example.ui.components.toGoalPlantSpecies

@Composable
fun SanctuaryScreen(
  uiState: BudgetUiState,
  onAddGoal: () -> Unit,
  onEditGoal: (SavingsGoal) -> Unit,
  onContributeGoal: (SavingsGoal) -> Unit,
  onHarvestGoal: (SavingsGoal) -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalSaved = remember(uiState.goals) { uiState.goals.sumOf { it.currentSavedCentavos } }
  val bloomedCount =
    remember(uiState.goals) {
      uiState.goals.count { it.isCompleted || (it.targetAmountCentavos > 0L && it.currentSavedCentavos >= it.targetAmountCentavos) }
    }
  val avgProgressPercent =
    remember(uiState.goals) {
      if (uiState.goals.isEmpty()) 0
      else {
        val avg =
          uiState.goals
            .map { g ->
              if (g.targetAmountCentavos > 0L)
                (g.currentSavedCentavos.toFloat() / g.targetAmountCentavos.toFloat()).coerceIn(0f, 1f)
              else 0f
            }
            .average()
        (avg * 100.0).toInt().coerceIn(0, 100)
      }
    }
  val isLanternNight = uiState.payCycleConfig.darkModeEnabled
  val haptics = LocalHapticFeedback.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeading(
            title = "Savings Sanctuary",
            subtitle = "Every save helps your garden bloom",
          )
          Button(
            onClick = onAddGoal,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.testTag("add_savings_goal_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Plant Goal")
          }
        }
      }

      // Cozy Illustrated Ghibli Savings Garden Hero Card
      item {
        BreathingContainer {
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
            shadowElevation = if (isLanternNight) 6.dp else 3.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                Image(
                  painter = painterResource(id = R.drawable.img_savings_sprout),
                  contentDescription = "Glowing sprout growing inside a sunlit coin jar",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(38.dp)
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
                if (bloomedCount > 0) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp),
                      )
                      Text(
                        text = "$bloomedCount in full bloom",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
                  }
                }
              }

              Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Bottom,
                ) {
                  Column {
                    Text(
                      text = "Total Nurtured in Garden",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AnimatedPesoText(
                      targetCentavos = totalSaved,
                      style = MaterialTheme.typography.headlineMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                if (uiState.goals.isNotEmpty()) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    GardenOverviewPill(
                      label = "Growing",
                      value = "${uiState.goals.size}",
                      containerColor = MaterialTheme.colorScheme.primaryContainer,
                      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.weight(1f),
                    )
                    GardenOverviewPill(
                      label = "Full Bloom",
                      value = "$bloomedCount",
                      containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                      contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                      modifier = Modifier.weight(1f),
                    )
                    GardenOverviewPill(
                      label = "Avg Growth",
                      value = "$avgProgressPercent%",
                      containerColor = MaterialTheme.colorScheme.secondaryContainer,
                      contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (uiState.goals.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Plant a sunflower, sakura tree, lotus, or more",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  "Watch your sprout grow leaves and open its petals with each save—then harvest it straight to any wallet when it blooms.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(onClick = onAddGoal, shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Plant Goal")
              }
            }
          }
        }
      } else {
        itemsIndexed(items = uiState.goals, key = { _, g -> g.id }) { idx, goal ->
          val swatch = goal.pastelColorKey.toPastelColorKey().toSwatch()
          val progress =
            if (goal.targetAmountCentavos > 0L)
              (goal.currentSavedCentavos.toFloat() / goal.targetAmountCentavos.toFloat())
                .coerceIn(0f, 1f)
            else 0f
          val isFullBloom =
            goal.isCompleted ||
              (goal.targetAmountCentavos > 0L && goal.currentSavedCentavos >= goal.targetAmountCentavos)
          val stage = goalPlantStage(progress)
          val remainingCentavos = (goal.targetAmountCentavos - goal.currentSavedCentavos).coerceAtLeast(0L)
          val plantSpecies = goal.iconKey.toGoalPlantSpecies()

          StaggeredEntrance(index = idx) {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = MaterialTheme.colorScheme.surface,
              border =
                BorderStroke(
                  width = if (isFullBloom) 1.5.dp else 1.dp,
                  color =
                    if (isFullBloom) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
              shadowElevation = if (isFullBloom) 4.dp else 1.dp,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(24.dp))
                  .clickable { onEditGoal(goal) }
                  .testTag("goal_item_${goal.id}"),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  // Animated Growing Ghibli Plant Terrarium
                  GhibliGoalPlantTerrarium(
                    progress = progress,
                    swatch = swatch,
                    species = plantSpecies,
                    isLanternNight = isLanternNight,
                    width = 96.dp,
                    height = 112.dp,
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
                          text =
                            if (stage == GoalPlantStage.FULL_BLOOM) "Full Bloom"
                            else "${stage.label} • ${(progress * 100).toInt()}%",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color =
                            if (isFullBloom) MaterialTheme.colorScheme.onPrimaryContainer
                            else swatch.pillInk,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }

                    Text(
                      text =
                        "${CurrencyFormatter.formatPesoCompact(goal.currentSavedCentavos)} / ${CurrencyFormatter.formatPesoCompact(goal.targetAmountCentavos)}",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )

                    LinearProgressIndicator(
                      progress = { progress },
                      color = if (isFullBloom) MaterialTheme.colorScheme.primary else swatch.chartFill,
                      trackColor = swatch.pillBg,
                      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    )

                    Text(
                      text =
                        when {
                          isFullBloom && goal.currentSavedCentavos > 0L ->
                            "Ready to harvest to any card or wallet!"
                          isFullBloom -> "Harvested! Plant more anytime."
                          else ->
                            "${CurrencyFormatter.formatPesoCompact(remainingCentavos)} more to full bloom"
                        },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                // Interactive Nurture & Harvest Action Row
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (isFullBloom && goal.currentSavedCentavos > 0L) {
                    Button(
                      onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onHarvestGoal(goal)
                      },
                      shape = RoundedCornerShape(14.dp),
                      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                      modifier = Modifier.weight(1f).testTag("harvest_goal_${goal.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                      )
                      Spacer(Modifier.width(6.dp))
                      Text("Harvest to Card", maxLines = 1)
                    }
                    OutlinedButton(
                      onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onContributeGoal(goal)
                      },
                      shape = RoundedCornerShape(14.dp),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                      modifier = Modifier.testTag("goal_add_funds_${goal.id}"),
                    ) {
                      Text("+ Save")
                    }
                  } else {
                    if (goal.currentSavedCentavos > 0L) {
                      TextButton(
                        onClick = {
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          onHarvestGoal(goal)
                        },
                        modifier = Modifier.testTag("harvest_goal_${goal.id}"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.AccountBalanceWallet,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Harvest")
                      }
                    } else {
                      Text(
                        text = "Tap card to edit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp),
                      )
                    }
                    Spacer(Modifier.weight(1f))
                    FilledTonalButton(
                      onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onContributeGoal(goal)
                      },
                      shape = RoundedCornerShape(14.dp),
                      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                      modifier = Modifier.testTag("goal_add_funds_${goal.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(5.dp))
                      Text("Water & Save")
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GardenOverviewPill(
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
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.85f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}
