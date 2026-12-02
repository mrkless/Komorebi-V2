package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.IconKey
import com.example.data.model.PastelColorKey
import com.example.data.model.RecurringFrequency
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.domain.PayCycleConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
  initialType: CategoryType,
  editingCategory: Category?,
  onDismiss: () -> Unit,
  onSave: (id: Long, name: String, type: CategoryType, iconKey: String, pastelColorKey: String) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var name by remember { mutableStateOf(editingCategory?.name ?: "") }
  var type by remember { mutableStateOf(editingCategory?.type ?: initialType) }
  var iconKey by remember {
    mutableStateOf(editingCategory?.iconKey?.toIconKey() ?: IconKey.SPARKLE)
  }
  var colorKey by remember {
    mutableStateOf(editingCategory?.pastelColorKey?.toPastelColorKey() ?: PastelColorKey.SAGE_MIST)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (editingCategory == null) "Create Custom Category" else "Edit Category",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Category Name") },
          placeholder = { Text("e.g. Milk Tea, Pet Care, Gym") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          CategoryType.entries.forEach { t ->
            FilterChip(
              selected = type == t,
              onClick = { type = t },
              label = { Text(t.label) },
            )
          }
        }

        Text("Pastel Color", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PastelColorKey.entries.forEach { key ->
            val swatch = key.toSwatch()
            val selected = colorKey == key
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(swatch.pillBg)
                  .border(
                    width = if (selected) 2.dp else 0.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                  )
                  .clickable { colorKey = key },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = key.label, tint = swatch.pillInk, modifier = Modifier.size(16.dp))
              }
            }
          }
        }

        Text("Icon", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconKey.entries.forEach { icon ->
            val selected = iconKey == icon
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    if (selected) colorKey.toSwatch().pillBg
                    else MaterialTheme.colorScheme.surfaceVariant
                  )
                  .clickable { iconKey = icon },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = icon.vector,
                contentDescription = icon.label,
                tint =
                  if (selected) colorKey.toSwatch().pillInk
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isNotBlank()) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onSave(editingCategory?.id ?: 0L, name.trim(), type, iconKey.name, colorKey.name)
            onDismiss()
          }
        },
        enabled = name.isNotBlank(),
        modifier = Modifier.testTag("save_category_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerSheet(
  categories: List<Category>,
  onDismiss: () -> Unit,
  onAddCategory: () -> Unit,
  onEditCategory: (Category) -> Unit,
  onDeleteCategory: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("All Categories (${categories.size})", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onAddCategory) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add")
        }
      }

      categories.forEach { cat ->
        val swatch = cat.pastelColorKey.toPastelColorKey().toSwatch()
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(CircleShape).background(swatch.pillBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(cat.iconKey.toIconKey().vector, contentDescription = null, tint = swatch.pillInk)
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(cat.name, style = MaterialTheme.typography.titleSmall)
              Text(
                cat.type.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onEditCategory(cat) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit ${cat.name}")
            }
            if (!cat.isDefault) {
              IconButton(
                onClick = { onDeleteCategory(cat.id) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete ${cat.name}",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalEditorSheet(
  editingGoal: SavingsGoal?,
  cards: List<BankCard>,
  isLanternNight: Boolean = false,
  onDismiss: () -> Unit,
  onSaveGoal: (SavingsGoal) -> Unit,
  onDeleteGoal: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  var name by remember { mutableStateOf(editingGoal?.name ?: "") }
  var targetText by remember {
    mutableStateOf(
      editingGoal?.let { CurrencyFormatter.formatCentavosToInput(it.targetAmountCentavos) } ?: ""
    )
  }
  var monthlyText by remember {
    mutableStateOf(
      editingGoal?.takeIf { it.monthlyTargetCentavos > 0L }?.let {
        CurrencyFormatter.formatCentavosToInput(it.monthlyTargetCentavos)
      } ?: ""
    )
  }
  var colorKey by remember {
    mutableStateOf(editingGoal?.pastelColorKey?.toPastelColorKey() ?: PastelColorKey.SAKURA_BLUSH)
  }
  var selectedSpecies by remember {
    mutableStateOf(editingGoal?.iconKey?.toGoalPlantSpecies() ?: GoalPlantSpecies.SUNFLOWER)
  }
  var linkedCardId by remember { mutableStateOf(editingGoal?.linkedCardId) }
  var errorText by remember { mutableStateOf<String?>(null) }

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
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (editingGoal == null) "Plant a Savings Goal" else "Edit ${editingGoal.name}",
          style = MaterialTheme.typography.headlineSmall,
        )
        if (editingGoal != null) {
          IconButton(
            onClick = {
              onDeleteGoal(editingGoal.id)
              onDismiss()
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              Icons.Rounded.DeleteOutline,
              contentDescription = "Delete goal",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      // Botanical Plant Species Picker (8 Ghibli plants in a 2x4 greenhouse shelf)
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Choose Your Plant", style = MaterialTheme.typography.labelLarge)
        Text(
          text = "${selectedSpecies.displayName} — ${selectedSpecies.tagline}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      val swatch = colorKey.toSwatch()
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GoalPlantSpecies.entries.chunked(4).forEach { rowSpecies ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowSpecies.forEach { species ->
              val selected = selectedSpecies == species
              Surface(
                shape = RoundedCornerShape(16.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                  else MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      selectedSpecies = species
                    }
                    .testTag("goal_plant_${species.name.lowercase()}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  GhibliGoalPlantTerrarium(
                    progress = 1f,
                    swatch = swatch,
                    species = species,
                    isLanternNight = isLanternNight,
                    width = 58.dp,
                    height = 64.dp,
                  )
                  Text(
                    text = species.shortName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          errorText = null
        },
        label = { Text("Goal Name") },
        placeholder = { Text("e.g. Emergency Fund, Japan Trip, Laptop") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("goal_name_input"),
      )

      OutlinedTextField(
        value = targetText,
        onValueChange = {
          targetText = it
          errorText = null
        },
        label = { Text("Target Amount (₱)") },
        prefix = { Text("₱ ", fontWeight = FontWeight.Bold) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("goal_target_input"),
      )

      OutlinedTextField(
        value = monthlyText,
        onValueChange = { monthlyText = it },
        label = { Text("Monthly Savings Target (₱, Optional)") },
        prefix = { Text("₱ ", fontWeight = FontWeight.Bold) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      if (cards.isNotEmpty()) {
        Text("Preferred Source Card (Optional)", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = linkedCardId == null,
            onClick = { linkedCardId = null },
            label = { Text("Any Card") },
          )
          cards.forEach { card ->
            FilterChip(
              selected = linkedCardId == card.id,
              onClick = { linkedCardId = card.id },
              label = { Text(card.name) },
            )
          }
        }
      }

      Text("Blossom Tint", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PastelColorKey.entries.forEach { key ->
          val swatch = key.toSwatch()
          val selected = colorKey == key
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(swatch.chartFill.copy(alpha = 0.72f))
                .border(
                  width = if (selected) 2.5.dp else 0.dp,
                  color = MaterialTheme.colorScheme.primary,
                  shape = CircleShape,
                )
                .clickable { colorKey = key },
            contentAlignment = Alignment.Center,
          ) {
            if (selected) {
              Icon(Icons.Rounded.Check, contentDescription = key.label, tint = swatch.pillInk)
            }
          }
        }
      }

      if (errorText != null) {
        Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }

      Button(
        onClick = {
          if (name.isBlank()) {
            errorText = "Please enter a goal name."
            return@Button
          }
          val target = CurrencyFormatter.parsePesoToCentavos(targetText)
          if (target == null || target <= 0L) {
            errorText = "Please enter a valid target amount."
            return@Button
          }
          val monthly =
            if (monthlyText.isBlank()) 0L
            else CurrencyFormatter.parsePesoToCentavos(monthlyText) ?: 0L
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onSaveGoal(
            SavingsGoal(
              id = editingGoal?.id ?: 0L,
              name = name.trim(),
              targetAmountCentavos = target,
              monthlyTargetCentavos = monthly,
              currentSavedCentavos = editingGoal?.currentSavedCentavos ?: 0L,
              linkedCardId = linkedCardId,
              iconKey = selectedSpecies.name,
              pastelColorKey = colorKey.name,
              createdAtMillis = editingGoal?.createdAtMillis ?: System.currentTimeMillis(),
            )
          )
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_goal_button"),
      ) {
        Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (editingGoal == null) "Plant Savings Goal" else "Update Goal")
      }
    }
  }
}

@Composable
fun GoalContributionDialog(
  goal: SavingsGoal,
  cards: List<BankCard>,
  isLanternNight: Boolean = false,
  onDismiss: () -> Unit,
  onContribute: (cardId: Long, amountCentavos: Long, note: String) -> Unit,
  onWithdraw: (cardId: Long, amountCentavos: Long, note: String) -> Unit = { _, _, _ -> },
) {
  val haptics = LocalHapticFeedback.current
  val swatch = goal.pastelColorKey.toPastelColorKey().toSwatch()
  var isWithdrawMode by remember { mutableStateOf(false) }
  var amountText by remember {
    mutableStateOf(
      if (goal.monthlyTargetCentavos > 0L)
        CurrencyFormatter.formatCentavosToInput(goal.monthlyTargetCentavos)
      else ""
    )
  }
  var selectedCardId by remember {
    mutableStateOf(
      goal.linkedCardId?.takeIf { id -> cards.any { it.id == id } }
        ?: cards.firstOrNull { it.balanceCentavos > 0L }?.id
        ?: cards.firstOrNull()?.id
    )
  }
  var note by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val remainingCentavos = (goal.targetAmountCentavos - goal.currentSavedCentavos).coerceAtLeast(0L)
  val selectedCard = cards.firstOrNull { it.id == selectedCardId }
  val typedCentavos = CurrencyFormatter.parsePesoToCentavos(amountText) ?: 0L
  val insufficientBalance =
    !isWithdrawMode && selectedCard != null && typedCentavos > selectedCard.balanceCentavos
  val projectedSaved =
    if (isWithdrawMode) (goal.currentSavedCentavos - typedCentavos).coerceAtLeast(0L)
    else goal.currentSavedCentavos + typedCentavos
  val projectedProgress =
    if (goal.targetAmountCentavos > 0L)
      (projectedSaved.toFloat() / goal.targetAmountCentavos.toFloat()).coerceIn(0f, 1f)
    else 0f
  val projectedStage = goalPlantStage(projectedProgress)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        GhibliGoalPlantTerrarium(
          progress = projectedProgress,
          swatch = swatch,
          species = goal.iconKey.toGoalPlantSpecies(),
          isLanternNight = isLanternNight,
          width = 64.dp,
          height = 74.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isWithdrawMode) "Harvest ${goal.name}" else "Water ${goal.name}",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "${projectedStage.label} (${(projectedProgress * 100).toInt()}%) • ${CurrencyFormatter.formatPesoCompact(projectedSaved)} / ${CurrencyFormatter.formatPesoCompact(goal.targetAmountCentavos)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (goal.currentSavedCentavos > 0L) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !isWithdrawMode,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                isWithdrawMode = false
                errorText = null
              },
              label = { Text("Water & Save") },
              modifier = Modifier.testTag("goal_mode_save"),
            )
            FilterChip(
              selected = isWithdrawMode,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                isWithdrawMode = true
                errorText = null
              },
              label = { Text("Withdraw") },
              modifier = Modifier.testTag("goal_mode_withdraw"),
            )
          }
        }

        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it
            errorText = null
          },
          label = { Text(if (isWithdrawMode) "Withdraw Amount (₱)" else "Contribution Amount (₱)") },
          prefix = { Text("₱ ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          isError = insufficientBalance || errorText != null,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("goal_contrib_amount_input"),
        )

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("100", "500", "1000").forEach { preset ->
            FilterChip(
              selected = amountText == preset,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                amountText = preset
                errorText = null
              },
              label = { Text("₱$preset") },
            )
          }
          if (!isWithdrawMode && selectedCard != null && selectedCard.balanceCentavos > 0L) {
            val maxUsable =
              if (remainingCentavos > 0L) remainingCentavos.coerceAtMost(selectedCard.balanceCentavos)
              else selectedCard.balanceCentavos
            val maxStr = CurrencyFormatter.formatCentavosToInput(maxUsable)
            FilterChip(
              selected = amountText == maxStr,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                amountText = maxStr
                errorText = null
              },
              label = {
                Text(
                  if (maxUsable == remainingCentavos && remainingCentavos > 0L) "Full Bloom"
                  else "Max (${CurrencyFormatter.formatPesoCompact(maxUsable)})"
                )
              },
            )
          } else if (isWithdrawMode && goal.currentSavedCentavos > 0L) {
            val allStr = CurrencyFormatter.formatCentavosToInput(goal.currentSavedCentavos)
            FilterChip(
              selected = amountText == allStr,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                amountText = allStr
                errorText = null
              },
              label = { Text("All") },
            )
          }
        }

        if (cards.isEmpty()) {
          Text(
            "Add a wallet first so we can move funds with it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        } else {
          Text(
            text = if (isWithdrawMode) "Transfer To Card" else "From Card / Wallet",
            style = MaterialTheme.typography.labelLarge,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            cards.forEach { card ->
              FilterChip(
                selected = card.id == selectedCardId,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  selectedCardId = card.id
                  errorText = null
                },
                label = {
                  Text("${card.name} (${CurrencyFormatter.formatPesoCompact(card.balanceCentavos)})")
                },
              )
            }
          }
          if (insufficientBalance && selectedCard != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  "${selectedCard.name} only has ${CurrencyFormatter.formatPeso(selectedCard.balanceCentavos)} available. Pick a funded card or add funds first.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              )
            }
          }
        }
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note (Optional)") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
          Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val centavos = CurrencyFormatter.parsePesoToCentavos(amountText)
          val card = selectedCard
          if (centavos == null || centavos <= 0L) {
            errorText = "Enter a valid amount."
            return@Button
          }
          if (card == null) {
            errorText = "Select a wallet."
            return@Button
          }
          if (!isWithdrawMode && centavos > card.balanceCentavos) {
            errorText =
              "Not enough balance on ${card.name} (${CurrencyFormatter.formatPeso(card.balanceCentavos)} available)."
            return@Button
          }
          if (isWithdrawMode && centavos > goal.currentSavedCentavos) {
            errorText = "Exceeds saved goal amount."
            return@Button
          }
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          if (isWithdrawMode) {
            onWithdraw(card.id, centavos, note)
          } else {
            onContribute(card.id, centavos, note)
          }
          onDismiss()
        },
        enabled = !insufficientBalance,
        modifier = Modifier.testTag("confirm_goal_contrib_button"),
      ) {
        Icon(
          imageVector = if (isWithdrawMode) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.WaterDrop,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(if (isWithdrawMode) "Transfer" else "Water & Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun HarvestGoalDialog(
  goal: SavingsGoal,
  cards: List<BankCard>,
  isLanternNight: Boolean = false,
  onDismiss: () -> Unit,
  onHarvest: (cardId: Long, amountCentavos: Long, note: String, removeGoalAfter: Boolean) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val swatch = goal.pastelColorKey.toPastelColorKey().toSwatch()
  val initialProgress =
    if (goal.targetAmountCentavos > 0L)
      (goal.currentSavedCentavos.toFloat() / goal.targetAmountCentavos.toFloat()).coerceIn(0f, 1f)
    else 1f

  var amountText by remember {
    mutableStateOf(CurrencyFormatter.formatCentavosToInput(goal.currentSavedCentavos))
  }
  var selectedCardId by remember {
    mutableStateOf(goal.linkedCardId ?: cards.firstOrNull()?.id)
  }
  var note by remember { mutableStateOf("") }
  var removeGoalAfter by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val typedAmount = CurrencyFormatter.parsePesoToCentavos(amountText) ?: 0L
  val isFullHarvest = typedAmount >= goal.currentSavedCentavos && goal.currentSavedCentavos > 0L
  val selectedCard = cards.firstOrNull { it.id == selectedCardId }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        GhibliGoalPlantTerrarium(
          progress = initialProgress,
          swatch = swatch,
          species = goal.iconKey.toGoalPlantSpecies(),
          isLanternNight = isLanternNight,
          width = 66.dp,
          height = 76.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Harvest ${goal.name}",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Transfer your bloomed savings (${CurrencyFormatter.formatPesoCompact(goal.currentSavedCentavos)}) to any card",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it
            errorText = null
          },
          label = { Text("Harvest Amount (₱)") },
          prefix = { Text("₱ ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("harvest_amount_input"),
        )

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val allStr = CurrencyFormatter.formatCentavosToInput(goal.currentSavedCentavos)
          FilterChip(
            selected = amountText == allStr,
            onClick = {
              amountText = allStr
              errorText = null
            },
            label = { Text("All (${CurrencyFormatter.formatPesoCompact(goal.currentSavedCentavos)})") },
          )
          if (goal.currentSavedCentavos >= 200L) {
            val halfStr = CurrencyFormatter.formatCentavosToInput(goal.currentSavedCentavos / 2L)
            FilterChip(
              selected = amountText == halfStr,
              onClick = {
                amountText = halfStr
                errorText = null
              },
              label = { Text("Half") },
            )
          }
        }

        if (cards.isEmpty()) {
          Text(
            text = "Please add a card or wallet first in the Wallets tab.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        } else {
          Text("Destination Card / Wallet", style = MaterialTheme.typography.labelLarge)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cards.forEach { card ->
              val selected = card.id == selectedCardId
              val newBalance = card.balanceCentavos + typedAmount.coerceIn(0L, goal.currentSavedCentavos)
              Surface(
                shape = RoundedCornerShape(14.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border =
                  BorderStroke(
                    width = if (selected) 1.3.dp else 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      selectedCardId = card.id
                    }
                    .testTag("harvest_card_${card.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = card.name,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text =
                        if (selected && typedAmount > 0L)
                          "${CurrencyFormatter.formatPesoCompact(card.balanceCentavos)} → ${CurrencyFormatter.formatPesoCompact(newBalance)}"
                        else "Balance: ${CurrencyFormatter.formatPesoCompact(card.balanceCentavos)}",
                      style = MaterialTheme.typography.bodySmall,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Selected",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        if (isFullHarvest) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { removeGoalAfter = !removeGoalAfter }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = removeGoalAfter,
              onCheckedChange = { removeGoalAfter = it },
            )
            Text(
              text = "Clear this goal pot after harvesting",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note (Optional)") },
          placeholder = { Text("e.g. Ready for Trip to Japan!") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        if (errorText != null) {
          Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val centavos = CurrencyFormatter.parsePesoToCentavos(amountText)
          val cardId = selectedCardId
          if (centavos == null || centavos <= 0L) {
            errorText = "Enter a valid harvest amount."
            return@Button
          }
          if (centavos > goal.currentSavedCentavos) {
            errorText = "Exceeds saved goal amount."
            return@Button
          }
          if (cardId == null) {
            errorText = "Select a destination card."
            return@Button
          }
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onHarvest(cardId, centavos, note, removeGoalAfter)
          onDismiss()
        },
        modifier = Modifier.testTag("confirm_harvest_goal_button"),
      ) {
        Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(
          text =
            if (selectedCard != null && typedAmount > 0L)
              "Harvest to ${selectedCard.name}"
            else "Harvest to Card",
        )
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringRuleEditorSheet(
  editingRule: RecurringRule?,
  cards: List<BankCard>,
  categories: List<Category>,
  payCycleConfig: PayCycleConfig,
  onDismiss: () -> Unit,
  onSaveRule: (RecurringRule) -> Unit,
  onDeleteRule: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  var title by remember { mutableStateOf(editingRule?.title ?: "") }
  var type by remember { mutableStateOf(editingRule?.type ?: TransactionType.EXPENSE) }
  var amountText by remember {
    mutableStateOf(
      editingRule?.let { CurrencyFormatter.formatCentavosToInput(it.amountCentavos) } ?: ""
    )
  }
  var cardId by remember { mutableStateOf(editingRule?.cardId ?: cards.firstOrNull()?.id) }

  val filteredCats =
    remember(categories, type) {
      val catType = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
      categories.filter { it.type == catType }
    }
  var categoryId by remember(type, categories) {
    mutableStateOf(
      editingRule?.categoryId?.takeIf { id -> filteredCats.any { it.id == id } }
        ?: filteredCats.firstOrNull()?.id
    )
  }
  var frequency by remember {
    mutableStateOf(editingRule?.frequency ?: RecurringFrequency.MONTHLY)
  }
  var dayPrimary by remember {
    mutableIntStateOf(editingRule?.dayOfMonthPrimary ?: payCycleConfig.firstPayDay)
  }
  var daySecondary by remember {
    mutableIntStateOf(editingRule?.dayOfMonthSecondary ?: payCycleConfig.secondPayDay)
  }
  var isEomSecondary by remember {
    mutableStateOf(editingRule?.isEndOfMonthSecondary ?: payCycleConfig.isEndOfMonthSecond)
  }
  var autoPost by remember { mutableStateOf(editingRule?.autoPost ?: false) }
  var startOption by remember { mutableIntStateOf(0) } // 0=Today, 1=Next Cycle Date
  var errorText by remember { mutableStateOf<String?>(null) }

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
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (editingRule == null) "Schedule Recurring Item" else "Edit Schedule",
          style = MaterialTheme.typography.headlineSmall,
        )
        if (editingRule != null) {
          IconButton(
            onClick = {
              onDeleteRule(editingRule.id)
              onDismiss()
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              Icons.Rounded.DeleteOutline,
              contentDescription = "Delete schedule",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      val ruleTypes = listOf(TransactionType.EXPENSE, TransactionType.INCOME)
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ruleTypes.forEachIndexed { idx, t ->
          SegmentedButton(
            selected = type == t,
            onClick = { type = t },
            shape = SegmentedButtonDefaults.itemShape(idx, ruleTypes.size),
          ) {
            Text(if (t == TransactionType.EXPENSE) "Recurring Bill" else "Recurring Paycheck")
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          errorText = null
        },
        label = { Text("Schedule Name") },
        placeholder = { Text("e.g. Apartment Rent, Fiber Plan, BDO Payroll") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("recurring_title_input"),
      )

      OutlinedTextField(
        value = amountText,
        onValueChange = {
          amountText = it
          errorText = null
        },
        label = { Text("Amount (₱)") },
        prefix = { Text("₱ ", fontWeight = FontWeight.Bold) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("recurring_amount_input"),
      )

      if (cards.isNotEmpty()) {
        Text("Bank Card", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          cards.forEach { card ->
            FilterChip(
              selected = cardId == card.id,
              onClick = { cardId = card.id },
              label = { Text(card.name) },
            )
          }
        }
      }

      Text("Category", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        filteredCats.forEach { cat ->
          FilterChip(
            selected = categoryId == cat.id,
            onClick = { categoryId = cat.id },
            label = { Text(cat.name) },
          )
        }
      }

      Text("Frequency", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RecurringFrequency.entries.forEach { freq ->
          FilterChip(
            selected = frequency == freq,
            onClick = { frequency = freq },
            label = { Text(freq.label) },
          )
        }
      }

      if (frequency == RecurringFrequency.MONTHLY || frequency == RecurringFrequency.SEMI_MONTHLY) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          DayNumberStepper(
            label = if (frequency == RecurringFrequency.SEMI_MONTHLY) "1st Day" else "Day of Month",
            day = dayPrimary,
            onDayChange = { dayPrimary = it },
            modifier = Modifier.weight(1f),
          )
          if (frequency == RecurringFrequency.SEMI_MONTHLY) {
            Column(modifier = Modifier.weight(1f)) {
              DayNumberStepper(
                label = if (isEomSecondary) "2nd Day (EOM)" else "2nd Day",
                day = daySecondary,
                onDayChange = {
                  daySecondary = it
                  isEomSecondary = false
                },
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = isEomSecondary, onCheckedChange = { isEomSecondary = it })
                Spacer(Modifier.width(6.dp))
                Text("End of Month", style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }

      if (editingRule == null) {
        Text("First Due Date", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = startOption == 0,
            onClick = { startOption = 0 },
            label = { Text("Today") },
          )
          FilterChip(
            selected = startOption == 1,
            onClick = { startOption = 1 },
            label = { Text("Next Scheduled Date") },
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Auto-Post on Due Date", style = MaterialTheme.typography.titleSmall)
            Text(
              "Automatically update card balance when due, or ask first.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(checked = autoPost, onCheckedChange = { autoPost = it })
        }
      }

      if (errorText != null) {
        Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }

      Button(
        onClick = {
          if (title.isBlank()) {
            errorText = "Please enter a title."
            return@Button
          }
          val amt = CurrencyFormatter.parsePesoToCentavos(amountText)
          val selectedCard = cardId
          if (amt == null || amt <= 0L) {
            errorText = "Please enter a valid amount."
            return@Button
          }
          if (selectedCard == null) {
            errorText = "Please add a bank card first."
            return@Button
          }
          val todayStart = PayCycleCalculator.startOfDay(System.currentTimeMillis())
          val nextDue =
            editingRule?.nextDueDateMillis
              ?: if (startOption == 0) {
                todayStart
              } else {
                PayCycleCalculator.advanceRecurringDueDate(
                  currentDueMillis = todayStart,
                  frequency = frequency,
                  dayPrimary = dayPrimary,
                  daySecondary = daySecondary,
                  isEndOfMonthSecondary = isEomSecondary,
                )
              }

          onSaveRule(
            RecurringRule(
              id = editingRule?.id ?: 0L,
              title = title.trim(),
              type = type,
              amountCentavos = amt,
              cardId = selectedCard,
              categoryId = categoryId,
              frequency = frequency,
              dayOfMonthPrimary = dayPrimary,
              dayOfMonthSecondary = if (frequency == RecurringFrequency.SEMI_MONTHLY) daySecondary else null,
              isEndOfMonthSecondary = isEomSecondary,
              nextDueDateMillis = nextDue,
              autoPost = autoPost,
              isActive = editingRule?.isActive ?: true,
            )
          )
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_recurring_button"),
      ) {
        Text(if (editingRule == null) "Save Schedule" else "Update Schedule")
      }
    }
  }
}

@Composable
private fun DayNumberStepper(
  label: String,
  day: Int,
  onDayChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(6.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { onDayChange(if (day <= 1) 31 else day - 1) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("-")
        }
        Text(
          text = "$day",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        OutlinedButton(
          onClick = { onDayChange(if (day >= 31) 1 else day + 1) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("+")
        }
      }
    }
  }
}
