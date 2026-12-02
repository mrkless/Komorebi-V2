package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.CardType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.data.repository.GoalSplitAllocation
import com.example.domain.CurrencyFormatter
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEntrySheet(
  initialType: TransactionType,
  preselectedCardId: Long?,
  editingTransaction: LedgerTransaction?,
  cards: List<BankCard>,
  categories: List<Category>,
  goals: List<SavingsGoal>,
  isLanternNight: Boolean = false,
  onDismiss: () -> Unit,
  onSaveDeposit: (
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    isPaycheck: Boolean,
    timestampMillis: Long,
    goalSplits: List<GoalSplitAllocation>,
    deductSplitsFromCard: Boolean,
  ) -> Unit,
  onSaveExpense: (
    cardId: Long,
    amountCentavos: Long,
    categoryId: Long?,
    note: String,
    timestampMillis: Long,
  ) -> Unit,
  onSaveTransfer: (
    fromCardId: Long,
    toCardId: Long,
    amountCentavos: Long,
    note: String,
    timestampMillis: Long,
  ) -> Unit,
  onUpdateTransaction: (LedgerTransaction) -> Unit,
  onDeleteTransaction: (Long) -> Unit,
  onRequestNewCategory: (CategoryType, (Long) -> Unit) -> Unit,
  @Suppress("UNUSED_PARAMETER") onRequestAddCard: () -> Unit = {},
) {
  val isEditing = editingTransaction != null
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current

  // Locked ledger mode: Add, Spend, and Transfer are separate ledgers with no switching inside
  val ledgerType =
    remember(editingTransaction, initialType) {
      editingTransaction?.type?.let {
        if (it == TransactionType.GOAL_CONTRIBUTION) TransactionType.EXPENSE else it
      } ?: initialType
    }

  var amountText by remember {
    mutableStateOf(
      editingTransaction?.let { CurrencyFormatter.formatCentavosToInput(it.amountCentavos) } ?: ""
    )
  }
  var selectedCardId by remember {
    mutableStateOf(editingTransaction?.cardId ?: preselectedCardId ?: cards.firstOrNull()?.id)
  }
  var toCardId by remember {
    mutableStateOf(
      editingTransaction?.toCardId
        ?: cards.firstOrNull { it.id != (preselectedCardId ?: cards.firstOrNull()?.id) }?.id
    )
  }

  LaunchedEffect(cards) {
    if (selectedCardId == null || cards.none { it.id == selectedCardId }) {
      selectedCardId = cards.firstOrNull()?.id
    }
    if (toCardId == null || toCardId == selectedCardId || cards.none { it.id == toCardId }) {
      toCardId = cards.firstOrNull { it.id != selectedCardId }?.id
    }
  }

  val filteredCategories =
    remember(categories, ledgerType) {
      val catType =
        if (ledgerType == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
      categories.filter { it.type == catType }
    }

  var selectedCategoryId by remember(ledgerType, categories) {
    mutableStateOf(
      editingTransaction?.categoryId?.takeIf { id -> filteredCategories.any { it.id == id } }
        ?: filteredCategories.firstOrNull()?.id
    )
  }
  var showAllCategories by remember { mutableStateOf(false) }
  var note by remember { mutableStateOf(editingTransaction?.note ?: "") }
  var selectedTimestampMillis by remember(editingTransaction) {
    mutableStateOf(editingTransaction?.timestampMillis ?: System.currentTimeMillis())
  }
  var showDatePicker by remember { mutableStateOf(false) }
  val selectedCategoryObj =
    remember(filteredCategories, selectedCategoryId) {
      filteredCategories.firstOrNull { it.id == selectedCategoryId }
    }
  val isPaycheck =
    editingTransaction?.isPaycheck
      ?: (ledgerType == TransactionType.INCOME &&
        selectedCategoryObj?.name?.contains("salary", ignoreCase = true) == true)

  var enableGoalSplit by remember { mutableStateOf(false) }
  var deductSplitsFromCard by remember { mutableStateOf(true) }
  val splitInputs = remember { mutableStateMapOf<Long, String>() }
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      LedgerModeCrest(
        type = ledgerType,
        isEditing = isEditing,
        isLanternNight = isLanternNight,
        onDelete =
          if (isEditing && editingTransaction != null) {
            {
              onDeleteTransaction(editingTransaction.id)
              onDismiss()
            }
          } else null,
      )

      LedgerAmountAndDateCard(
        amountText = amountText,
        onAmountChange = {
          amountText = it
          errorText = null
        },
        isEditing = isEditing,
        selectedTimestampMillis = selectedTimestampMillis,
        onSelectTimestamp = { selectedTimestampMillis = it },
        onOpenDatePicker = { showDatePicker = true },
      )

      if (ledgerType == TransactionType.TRANSFER) {
        LedgerTransferFlowCard(
          cards = cards,
          selectedFromCardId = selectedCardId,
          selectedToCardId = toCardId,
          onSelectFromCard = { cardId ->
            selectedCardId = cardId
            if (toCardId == cardId) {
              toCardId = cards.firstOrNull { it.id != cardId }?.id
            }
          },
          onSelectToCard = { toCardId = it },
          onSwapWallets = {
            val from = selectedCardId
            val to = toCardId
            if (from != null && to != null && from != to) {
              selectedCardId = to
              toCardId = from
            }
          },
          note = note,
          onNoteChange = { note = it },
        )
      } else {
        val orderedCategories =
          remember(filteredCategories, selectedCategoryId) {
            val selected = filteredCategories.firstOrNull { it.id == selectedCategoryId }
            if (selected == null) filteredCategories
            else listOf(selected) + filteredCategories.filter { it.id != selected.id }
          }

        LedgerWalletAndCategoryCard(
          type = ledgerType,
          cards = cards,
          selectedCardId = selectedCardId,
          onSelectCard = { selectedCardId = it },
          orderedCategories = orderedCategories,
          selectedCategoryId = selectedCategoryId,
          showAllCategories = showAllCategories,
          onToggleShowAllCategories = { showAllCategories = !showAllCategories },
          onSelectCategory = {
            selectedCategoryId = it
            showAllCategories = false
          },
          onRequestNewCategory = onRequestNewCategory,
          note = note,
          onNoteChange = { note = it },
        )
      }

      if (ledgerType == TransactionType.INCOME && !isEditing && goals.any { !it.isCompleted }) {
        LedgerGoalSplitCard(
          goals = goals,
          amountText = amountText,
          enableGoalSplit = enableGoalSplit,
          onToggleGoalSplit = { enableGoalSplit = it },
          deductSplitsFromCard = deductSplitsFromCard,
          onToggleDeductSplits = { deductSplitsFromCard = it },
          splitInputs = splitInputs,
        )
      }

      if (errorText != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }

      val (ctaBg, ctaInk) =
        when {
          isEditing -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
          ledgerType == TransactionType.EXPENSE ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
          ledgerType == TransactionType.TRANSFER ->
            MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
          else -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        }

      Button(
        onClick = {
          val centavos = CurrencyFormatter.parsePesoToCentavos(amountText)
          val cardId = selectedCardId
          if (centavos == null || centavos <= 0L) {
            errorText = "Please enter a valid Peso amount greater than 0."
            return@Button
          }
          if (cardId == null) {
            errorText = "Please add and select a wallet first."
            return@Button
          }
          if (isEditing && editingTransaction != null) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onUpdateTransaction(
              editingTransaction.copy(
                amountCentavos = centavos,
                cardId = cardId,
                toCardId = if (editingTransaction.type == TransactionType.TRANSFER) toCardId else null,
                categoryId = selectedCategoryId,
                note = note.trim(),
                timestampMillis = selectedTimestampMillis,
                isPaycheck = isPaycheck,
              )
            )
            onDismiss()
            return@Button
          }

          when (ledgerType) {
            TransactionType.INCOME -> {
              val splits =
                if (enableGoalSplit) {
                  splitInputs.entries.mapNotNull { (goalId, txt) ->
                    val splitAmt = CurrencyFormatter.parsePesoToCentavos(txt) ?: 0L
                    if (splitAmt > 0L) GoalSplitAllocation(goalId, splitAmt) else null
                  }
                } else emptyList()
              val splitTotal = splits.sumOf { it.amountCentavos }
              if (deductSplitsFromCard && splitTotal > centavos) {
                errorText = "Goal splits total exceeds your deposit amount."
                return@Button
              }
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onSaveDeposit(
                cardId,
                centavos,
                selectedCategoryId,
                note,
                isPaycheck,
                selectedTimestampMillis,
                splits,
                deductSplitsFromCard,
              )
              onDismiss()
            }
            TransactionType.EXPENSE -> {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onSaveExpense(cardId, centavos, selectedCategoryId, note, selectedTimestampMillis)
              onDismiss()
            }
            TransactionType.TRANSFER -> {
              val destId = toCardId
              if (destId == null || destId == cardId) {
                errorText = "Please choose a different destination wallet."
                return@Button
              }
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onSaveTransfer(cardId, destId, centavos, note, selectedTimestampMillis)
              onDismiss()
            }
            TransactionType.GOAL_CONTRIBUTION -> Unit
          }
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ctaBg, contentColor = ctaInk),
        modifier =
          Modifier.fillMaxWidth().height(52.dp).bouncyPressScale().testTag("save_tx_button"),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
          text =
            if (isEditing) "Save Changes"
            else
              when (ledgerType) {
                TransactionType.INCOME -> "Add Money"
                TransactionType.TRANSFER -> "Move Money"
                else -> "Save Expense"
              },
          style = MaterialTheme.typography.titleMedium,
        )
      }

      if (isEditing && editingTransaction != null) {
        OutlinedButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onDeleteTransaction(editingTransaction.id)
            onDismiss()
          },
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier =
            Modifier.fillMaxWidth().height(48.dp).testTag("delete_tx_bottom_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text("Delete Record")
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedTimestampMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { utcMillis ->
              val utcCal =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
              val localCal =
                Calendar.getInstance().apply {
                  timeInMillis = selectedTimestampMillis
                  set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                  set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                  set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                }
              selectedTimestampMillis = localCal.timeInMillis
            }
            showDatePicker = false
          }
        ) {
          Text("Choose")
        }
      },
      dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankCardEditorSheet(
  editingCard: BankCard?,
  onDismiss: () -> Unit,
  onSaveCard: (BankCard) -> Unit,
  onArchiveCard: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  var accountKind by remember {
    mutableStateOf(
      when (editingCard?.cardType) {
        CardType.CASH -> 2
        CardType.EWALLET -> 1
        else -> 0
      }
    )
  } // 0=Bank Card, 1=E-Wallet, 2=Cash
  var name by remember { mutableStateOf(editingCard?.name ?: "") }
  var bankLabel by remember { mutableStateOf(editingCard?.bankLabel ?: "BDO") }
  var cardType by remember { mutableStateOf(editingCard?.cardType ?: CardType.PAYROLL) }
  var lastFour by remember { mutableStateOf(editingCard?.lastFour ?: "") }
  var balanceText by remember {
    mutableStateOf(
      editingCard?.let { CurrencyFormatter.formatCentavosToInput(it.balanceCentavos) } ?: ""
    )
  }
  var colorKey by remember {
    mutableStateOf(editingCard?.pastelColorKey?.toPastelColorKey() ?: PastelColorKey.SAGE_MIST)
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  val bankPresets =
    listOf("BDO", "BPI", "GoTyme", "MariBank", "UnionBank", "Metrobank", "Security Bank", "Landbank", "Custom")
  val ewalletPresets = listOf("GCash", "Maya", "MariBank", "GoTyme", "GrabPay", "Custom")

  val isUsingCustomProvider =
    accountKind != 2 &&
      !bankPresets.dropLast(1).any { it.equals(bankLabel, ignoreCase = true) } &&
      !ewalletPresets.dropLast(1).any { it.equals(bankLabel, ignoreCase = true) }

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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (editingCard == null) "Add Wallet" else "Edit ${editingCard.name}",
          style = MaterialTheme.typography.headlineSmall,
        )
        if (editingCard != null) {
          IconButton(
            onClick = {
              onArchiveCard(editingCard.id)
              onDismiss()
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("archive_card_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Archive wallet",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        val kinds = listOf("Bank Card", "E-Wallet", "Cash")
        kinds.forEachIndexed { idx, label ->
          SegmentedButton(
            selected = accountKind == idx,
            onClick = {
              accountKind = idx
              when (idx) {
                0 -> {
                  if (cardType == CardType.CASH || cardType == CardType.EWALLET) {
                    cardType = CardType.PAYROLL
                  }
                  if (bankLabel == "Cash" || ewalletPresets.dropLast(1).contains(bankLabel)) {
                    bankLabel = "BDO"
                  }
                }
                1 -> {
                  cardType = CardType.EWALLET
                  if (bankLabel == "Cash" || bankPresets.dropLast(1).contains(bankLabel)) {
                    bankLabel = "Maya"
                  }
                  if (name.isBlank() || name == "Cash on Hand") name = "Maya Wallet"
                }
                2 -> {
                  cardType = CardType.CASH
                  bankLabel = "Cash"
                  if (name.isBlank()) name = "Cash Pouch"
                  colorKey = PastelColorKey.BUTTERCREAM
                }
              }
            },
            shape = SegmentedButtonDefaults.itemShape(idx, kinds.size),
            modifier = Modifier.testTag("wallet_kind_${label.lowercase().replace(" ", "_")}"),
          ) {
            Text(label)
          }
        }
      }

      if (accountKind != 2) {
        val presets = if (accountKind == 1) ewalletPresets else bankPresets
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          presets.forEach { preset ->
            val isCustomChip = preset == "Custom"
            val selected =
              if (isCustomChip) isUsingCustomProvider
              else bankLabel.equals(preset, ignoreCase = true)
            FilterChip(
              selected = selected,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (isCustomChip) {
                  bankLabel = ""
                  if (presets.any { name.startsWith(it) }) name = ""
                } else {
                  bankLabel = preset
                  if (name.isBlank() || presets.any { name.startsWith(it) }) {
                    name = if (accountKind == 1) "$preset Wallet" else "$preset Card"
                  }
                }
              },
              leadingIcon =
                if (isCustomChip) {
                  { Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp)) }
                } else null,
              label = { Text(preset) },
              modifier = Modifier.testTag("preset_${preset.lowercase().replace(" ", "_")}"),
            )
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          errorText = null
        },
        label = { Text(if (accountKind == 2) "Cash Wallet Name" else "Wallet Nickname") },
        placeholder = {
          Text(
            when (accountKind) {
              2 -> "e.g. Cash on Hand"
              1 -> "e.g. Maya, MariBank, GoTyme, GCash"
              else -> "e.g. BDO Payroll, GoTyme, MariBank"
            }
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("card_name_input"),
      )

      if (accountKind != 2) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = bankLabel,
            onValueChange = { bankLabel = it },
            label = { Text("Bank / E-Wallet Name") },
            placeholder = { Text("e.g. Maya, MariBank, GoTyme, Custom") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier =
              Modifier.weight(if (accountKind == 0) 1.2f else 1f).testTag("card_provider_input"),
          )
          if (accountKind == 0) {
            OutlinedTextField(
              value = lastFour,
              onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) lastFour = it },
              label = { Text("Last 4") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.weight(0.75f),
            )
          }
        }
      }

      OutlinedTextField(
        value = balanceText,
        onValueChange = {
          balanceText = it
          errorText = null
        },
        label = { Text(if (editingCard == null) "Starting Balance (₱)" else "Current Balance (₱)") },
        placeholder = { Text("e.g. 5000") },
        prefix = { Text("₱ ", fontWeight = FontWeight.Bold) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("card_balance_input"),
      )

      if (accountKind == 0) {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(CardType.PAYROLL, CardType.DEBIT, CardType.SAVINGS, CardType.CREDIT).forEach { type ->
            FilterChip(
              selected = cardType == type,
              onClick = { cardType = type },
              label = { Text(type.label) },
            )
          }
        }
      }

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
                .background(swatch.gradientStart)
                .border(
                  width = if (selected) 2.5.dp else 1.dp,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                  shape = CircleShape,
                )
                .clickable { colorKey = key },
            contentAlignment = Alignment.Center,
          ) {
            if (selected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = key.label,
                tint = swatch.pillInk,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      if (errorText != null) {
        Text(
          text = errorText!!,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            if (name.isBlank()) {
              errorText = "Please enter a wallet name."
              return@Button
            }
            val balance =
              if (balanceText.isBlank()) 0L
              else CurrencyFormatter.parsePesoToCentavos(balanceText)
            if (balance == null) {
              errorText = "Please enter a valid amount."
              return@Button
            }
            val defaultProvider = if (accountKind == 1) "E-Wallet" else "Bank"
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onSaveCard(
              BankCard(
                id = editingCard?.id ?: 0L,
                name = name.trim(),
                bankLabel =
                  if (accountKind == 2) "Cash"
                  else bankLabel.trim().ifBlank { name.trim().ifBlank { defaultProvider } },
                cardType = cardType,
                lastFour = if (accountKind == 0) lastFour.trim() else "",
                balanceCentavos = balance,
                pastelColorKey = colorKey.name,
                isArchived = false,
                createdAtMillis = editingCard?.createdAtMillis ?: System.currentTimeMillis(),
              )
            )
            onDismiss()
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1.4f).height(48.dp).testTag("save_card_button"),
        ) {
          Text(if (editingCard == null) "Save" else "Update")
        }
      }
    }
  }
}
