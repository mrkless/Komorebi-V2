package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.CardType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator

@Composable
internal fun LedgerModeCrest(
  type: TransactionType,
  isEditing: Boolean,
  isLanternNight: Boolean,
  onDelete: (() -> Unit)?,
) {
  val crestBrush =
    when (type) {
      TransactionType.INCOME ->
        if (isLanternNight) Brush.horizontalGradient(listOf(Color(0xFF282214), Color(0xFF1F271E), Color(0xFF1F1D19)))
        else Brush.horizontalGradient(listOf(Color(0xFFE0F0DC), Color(0xFFFBF5E3), Color(0xFFF2F6EA)))
      TransactionType.TRANSFER ->
        if (isLanternNight) Brush.horizontalGradient(listOf(Color(0xFF1A2833), Color(0xFF1D222B), Color(0xFF1E2827)))
        else Brush.horizontalGradient(listOf(Color(0xFFDDECF6), Color(0xFFF6F9FC), Color(0xFFE3F2ED)))
      else ->
        if (isLanternNight) Brush.horizontalGradient(listOf(Color(0xFF2D1D21), Color(0xFF231C1E), Color(0xFF282119)))
        else Brush.horizontalGradient(listOf(Color(0xFFF8E5E7), Color(0xFFFDF6F0), Color(0xFFFBF3E4)))
    }

  val title =
    when {
      isEditing && type == TransactionType.INCOME -> "Edit Income"
      isEditing && type == TransactionType.TRANSFER -> "Edit Transfer"
      isEditing -> "Edit Expense"
      type == TransactionType.INCOME -> "Add to Wallet"
      type == TransactionType.TRANSFER -> "Transfer Funds"
      else -> "Log Expense"
    }

  val subtitle =
    when (type) {
      TransactionType.INCOME -> "Tuck salary, income, or cash-in gently"
      TransactionType.TRANSFER -> "Move balances calmly between wallets"
      else -> "Note what you spent in your ledger"
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().background(crestBrush)) {
      MeadowFloatingMotes(isLanternNight = isLanternNight, modifier = Modifier.matchParentSize())
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        GhibliSpiritMascot(
          isLanternNight = isLanternNight,
          mood =
            when (type) {
              TransactionType.INCOME -> PokoMood.HAPPY
              TransactionType.TRANSFER -> PokoMood.CALM
              else -> if (isLanternNight) PokoMood.COZY_NIGHT else PokoMood.CALM
            },
          modifier = Modifier.size(40.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (onDelete != null) {
          IconButton(
            onClick = onDelete,
            modifier =
              Modifier.clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .minimumInteractiveComponentSize()
                .testTag("delete_tx_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete transaction",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun LedgerAmountAndDateCard(
  amountText: String,
  onAmountChange: (String) -> Unit,
  isEditing: Boolean,
  selectedTimestampMillis: Long,
  onSelectTimestamp: (Long) -> Unit,
  onOpenDatePicker: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val todayStart = remember { PayCycleCalculator.startOfDay(System.currentTimeMillis()) }
  val yesterdayStart = remember {
    PayCycleCalculator.startOfDay(System.currentTimeMillis() - 86_400_000L)
  }
  val selectedDayStart = PayCycleCalculator.startOfDay(selectedTimestampMillis)
  val isTodaySelected = selectedDayStart == todayStart
  val isYesterdaySelected = selectedDayStart == yesterdayStart
  val isCustomDateSelected = !isTodaySelected && !isYesterdaySelected

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = amountText,
        onValueChange = onAmountChange,
        label = { Text("Amount (₱)") },
        placeholder = { Text("0.00") },
        prefix = {
          Text(
            "₱ ",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        },
        textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
      )

      if (!isEditing) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("100", "500", "1000", "5000").forEach { preset ->
            val selected = amountText == preset
            SoftLedgerPill(
              label = "₱$preset",
              selected = selected,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAmountChange(preset)
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SoftLedgerPill(
          label = "Today",
          selected = isTodaySelected,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectTimestamp(System.currentTimeMillis())
          },
          modifier = Modifier.testTag("tx_date_today"),
        )
        SoftLedgerPill(
          label = "Yesterday",
          selected = isYesterdaySelected,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectTimestamp(System.currentTimeMillis() - 86_400_000L)
          },
          modifier = Modifier.testTag("tx_date_yesterday"),
        )
        SoftLedgerPill(
          label =
            if (isCustomDateSelected) PayCycleCalculator.formatShortDate(selectedTimestampMillis)
            else "Pick Date",
          icon = Icons.Rounded.CalendarToday,
          selected = isCustomDateSelected,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenDatePicker()
          },
          modifier = Modifier.weight(1f).testTag("tx_date_pick"),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LedgerWalletAndCategoryCard(
  type: TransactionType,
  cards: List<BankCard>,
  selectedCardId: Long?,
  onSelectCard: (Long) -> Unit,
  orderedCategories: List<Category>,
  selectedCategoryId: Long?,
  showAllCategories: Boolean,
  onToggleShowAllCategories: () -> Unit,
  onSelectCategory: (Long) -> Unit,
  onRequestNewCategory: (CategoryType, (Long) -> Unit) -> Unit,
  note: String,
  onNoteChange: (String) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (cards.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Add a Cash, Bank, or E-Wallet account in the Wallets tab first.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = if (type == TransactionType.INCOME) "Deposit Into" else "Pay From",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            cards.forEach { card ->
              MiniWalletChip(
                card = card,
                selected = card.id == selectedCardId,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectCard(card.id)
                },
                modifier = Modifier.testTag("select_card_${card.id}"),
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Category",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (orderedCategories.size > 4) {
              TextButton(
                onClick = onToggleShowAllCategories,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.testTag("toggle_all_categories_button"),
              ) {
                Text(if (showAllCategories) "Less" else "All (${orderedCategories.size})")
                Spacer(Modifier.width(2.dp))
                Icon(
                  imageVector =
                    if (showAllCategories) Icons.Rounded.KeyboardArrowUp
                    else Icons.Rounded.KeyboardArrowDown,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            TextButton(
              onClick = {
                val targetType =
                  if (type == TransactionType.INCOME) CategoryType.INCOME
                  else CategoryType.EXPENSE
                onRequestNewCategory(targetType) { createdId -> onSelectCategory(createdId) }
              },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              modifier = Modifier.testTag("inline_new_category_button"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(2.dp))
              Text("New")
            }
          }
        }

        val renderCategoryChip: @Composable (Category) -> Unit = { cat ->
          val isSelected = cat.id == selectedCategoryId
          val swatch = cat.pastelColorKey.toPastelColorKey().toSwatch()
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) swatch.pillBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            modifier =
              Modifier.clip(RoundedCornerShape(16.dp))
                .border(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                  shape = RoundedCornerShape(16.dp),
                )
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectCategory(cat.id)
                }
                .testTag("cat_chip_${cat.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(24.dp)
                    .clip(CircleShape)
                    .background(
                      if (isSelected) swatch.gradientStart else swatch.pillBg.copy(alpha = 0.72f)
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = cat.iconKey.toIconKey().vector,
                  contentDescription = null,
                  tint = swatch.pillInk,
                  modifier = Modifier.size(14.dp),
                )
              }
              Text(
                text = cat.name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) swatch.pillInk else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }

        if (showAllCategories) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            orderedCategories.forEach { cat -> renderCategoryChip(cat) }
          }
        } else {
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            orderedCategories.forEach { cat -> renderCategoryChip(cat) }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      OutlinedTextField(
        value = note,
        onValueChange = onNoteChange,
        label = { Text("Note (Optional)") },
        placeholder = {
          Text(
            if (type == TransactionType.INCOME) "e.g. Payday, Freelance, Gift..."
            else "e.g. Coffee, Lunch, Grab..."
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("tx_note_input"),
      )
    }
  }
}

@Composable
internal fun LedgerTransferFlowCard(
  cards: List<BankCard>,
  selectedFromCardId: Long?,
  selectedToCardId: Long?,
  onSelectFromCard: (Long) -> Unit,
  onSelectToCard: (Long) -> Unit,
  onSwapWallets: () -> Unit,
  note: String,
  onNoteChange: (String) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (cards.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Add Cash, Bank, or E-Wallet accounts in the Wallets tab first.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(text = "From Wallet", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            cards.forEach { card ->
              MiniWalletChip(
                card = card,
                selected = card.id == selectedFromCardId,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectFromCard(card.id)
                },
                modifier = Modifier.testTag("select_card_${card.id}"),
              )
            }
          }
        }

        // Cozy Transfer Bridge with one-tap Swap
        val destinationCards = cards.filter { it.id != selectedFromCardId }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .clickable(enabled = destinationCards.isNotEmpty()) {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSwapWallets()
                }
                .testTag("swap_transfer_wallets_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (destinationCards.isNotEmpty()) Icons.Rounded.SwapVert else Icons.Rounded.ArrowDownward,
                contentDescription = "Swap wallets",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = if (destinationCards.isNotEmpty()) "Swap" else "To",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
          HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(text = "To Wallet", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          if (destinationCards.isEmpty()) {
            Text(
              text = "Add a second card or e-wallet in the Wallets tab to move money.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              destinationCards.forEach { card ->
                MiniWalletChip(
                  card = card,
                  selected = card.id == selectedToCardId,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectToCard(card.id)
                  },
                )
              }
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      OutlinedTextField(
        value = note,
        onValueChange = onNoteChange,
        label = { Text("Note (Optional)") },
        placeholder = { Text("e.g. Maya Top-up, Cash Withdrawal...") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("tx_note_input"),
      )
    }
  }
}

@Composable
internal fun LedgerGoalSplitCard(
  goals: List<SavingsGoal>,
  amountText: String,
  enableGoalSplit: Boolean,
  onToggleGoalSplit: (Boolean) -> Unit,
  deductSplitsFromCard: Boolean,
  onToggleDeductSplits: (Boolean) -> Unit,
  splitInputs: MutableMap<Long, String>,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Split to Savings Garden", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            text = "Nurture your goals straight from this income",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = enableGoalSplit,
          onCheckedChange = onToggleGoalSplit,
          modifier = Modifier.testTag("toggle_goal_split"),
        )
      }

      AnimatedVisibility(visible = enableGoalSplit) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val depositCentavos = CurrencyFormatter.parsePesoToCentavos(amountText) ?: 0L
          goals
            .filter { !it.isCompleted }
            .forEach { goal ->
              val currentInput = splitInputs[goal.id] ?: ""
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Savings,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(goal.name, style = MaterialTheme.typography.labelLarge)
                  if (depositCentavos > 0L) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      listOf(10, 20).forEach { pct ->
                        Text(
                          text = "$pct%",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                          modifier =
                            Modifier.clip(RoundedCornerShape(8.dp))
                              .background(MaterialTheme.colorScheme.primaryContainer)
                              .clickable {
                                val split = (depositCentavos * pct) / 100L
                                splitInputs[goal.id] = CurrencyFormatter.formatCentavosToInput(split)
                              }
                              .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                  }
                }
                OutlinedTextField(
                  value = currentInput,
                  onValueChange = { splitInputs[goal.id] = it },
                  placeholder = { Text("0") },
                  prefix = { Text("₱") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  singleLine = true,
                  modifier = Modifier.width(116.dp),
                )
              }
            }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = deductSplitsFromCard,
              onCheckedChange = onToggleDeductSplits,
            )
            Text(
              text = "Set aside from wallet balance",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SoftLedgerPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
      else null,
    modifier = modifier.heightIn(min = 36.dp).clip(RoundedCornerShape(50)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun MiniWalletChip(
  card: BankCard,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val swatch = card.pastelColorKey.toPastelColorKey().toSwatch()
  val icon =
    when (card.cardType) {
      CardType.CASH -> Icons.Rounded.AccountBalanceWallet
      CardType.EWALLET -> Icons.Rounded.Smartphone
      else -> Icons.Rounded.AccountBalance
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (selected) swatch.pillBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    border =
      BorderStroke(
        width = if (selected) 1.6.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
      ),
    modifier = modifier.height(52.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier.size(26.dp).clip(CircleShape).background(swatch.gradientStart),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = swatch.pillInk,
          modifier = Modifier.size(14.dp),
        )
      }
      Column {
        Text(
          text = card.name,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (selected) swatch.pillInk else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = CurrencyFormatter.formatPesoCompact(card.balanceCentavos),
          style = MaterialTheme.typography.labelSmall,
          color =
            if (selected) swatch.pillInk.copy(alpha = 0.85f)
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
