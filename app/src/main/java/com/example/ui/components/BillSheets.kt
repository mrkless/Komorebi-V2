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
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.BillFrequency
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.IconKey
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import java.util.Calendar
import java.util.TimeZone

private data class BillPresetTemplate(
  val label: String,
  val title: String,
  val kind: BillKind,
  val isVariable: Boolean,
  val iconKey: IconKey,
  val colorKey: PastelColorKey,
  val categoryKeyword: String,
  val defaultInstallments: Int? = null,
)

private val billPresets =
  listOf(
    BillPresetTemplate(
      label = "Rent",
      title = "House Rent",
      kind = BillKind.COMMON,
      isVariable = false,
      iconKey = IconKey.HOME,
      colorKey = PastelColorKey.CLAY_TERRACOTTA,
      categoryKeyword = "rent",
    ),
    BillPresetTemplate(
      label = "Electricity",
      title = "Electricity Bill",
      kind = BillKind.UTILITY,
      isVariable = true,
      iconKey = IconKey.UTILITIES,
      colorKey = PastelColorKey.BUTTERCREAM,
      categoryKeyword = "electricity",
    ),
    BillPresetTemplate(
      label = "Water",
      title = "Water Bill",
      kind = BillKind.UTILITY,
      isVariable = true,
      iconKey = IconKey.WATER,
      colorKey = PastelColorKey.SKY_BREEZE,
      categoryKeyword = "electricity",
    ),
    BillPresetTemplate(
      label = "Internet",
      title = "Fiber Internet",
      kind = BillKind.UTILITY,
      isVariable = false,
      iconKey = IconKey.MOBILE,
      colorKey = PastelColorKey.LAVENDER_DEW,
      categoryKeyword = "mobile",
    ),
    BillPresetTemplate(
      label = "Subscription",
      title = "Streaming Plan",
      kind = BillKind.SUBSCRIPTION,
      isVariable = false,
      iconKey = IconKey.SUBSCRIPTION,
      colorKey = PastelColorKey.SAKURA_BLUSH,
      categoryKeyword = "leisure",
    ),
    BillPresetTemplate(
      label = "Installment",
      title = "Card Installment",
      kind = BillKind.INSTALLMENT,
      isVariable = false,
      iconKey = IconKey.CARD,
      colorKey = PastelColorKey.PEACH_HONEY,
      categoryKeyword = "shopping",
      defaultInstallments = 12,
    ),
  )

@Composable
fun BillCardItem(
  bill: Bill,
  cardName: String?,
  categoryName: String?,
  onPayClick: () -> Unit,
  onEditClick: () -> Unit,
  onSkipClick: () -> Unit,
  onTogglePauseClick: () -> Unit,
  onHistoryClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val swatch = bill.pastelColorKey.toPastelColorKey().toSwatch()
  val icon = bill.iconKey.toIconKey().vector
  val daysUntil = remember(bill.nextDueDateMillis) { PayCycleCalculator.daysUntilDue(bill.nextDueDateMillis) }

  val (statusLabel, statusBg, statusInk) =
    when {
      bill.status == BillStatus.COMPLETED ->
        Triple(
          "Paid Off",
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
        )
      bill.status == BillStatus.PAUSED ->
        Triple(
          "Paused",
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
        )
      daysUntil < 0 ->
        Triple(
          "Overdue ${-daysUntil}d",
          MaterialTheme.colorScheme.errorContainer,
          MaterialTheme.colorScheme.onErrorContainer,
        )
      daysUntil == 0 ->
        Triple(
          "Due Today",
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
      daysUntil == 1 ->
        Triple(
          "Due Tomorrow",
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
      else ->
        Triple(
          "In ${daysUntil}d",
          swatch.pillBg,
          swatch.pillInk,
        )
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (bill.status == BillStatus.UPCOMING && daysUntil <= 0) 1.4.dp else 1.dp,
        color =
          when {
            bill.status == BillStatus.UPCOMING && daysUntil < 0 ->
              MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            bill.status == BillStatus.UPCOMING && daysUntil == 0 ->
              MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.outlineVariant
          },
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .clickable { onEditClick() }
        .testTag("bill_item_${bill.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(swatch.pillBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = bill.kind.label,
            tint = swatch.pillInk,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = bill.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = bill.kind.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }

          val metaParts =
            buildList {
              add(bill.frequency.label)
              if (bill.status != BillStatus.COMPLETED) {
                add(PayCycleCalculator.formatShortDate(bill.nextDueDateMillis))
              }
              cardName?.let { add(it) } ?: categoryName?.let { add(it) }
            }
          Text(
            text = metaParts.joinToString(" • "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          val prefix = if (bill.isVariableAmount) "~" else ""
          Text(
            text = "$prefix${CurrencyFormatter.formatPeso(bill.amountCentavos)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color =
              if (bill.status == BillStatus.COMPLETED) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
          )
          Surface(shape = RoundedCornerShape(50), color = statusBg) {
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = statusInk,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      // Installment Progress Bar
      if (bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null && bill.totalInstallments > 0) {
        val total = bill.totalInstallments
        val paid = bill.paidInstallments.coerceIn(0, total)
        val remainingCount = (total - paid).coerceAtLeast(0)
        val progress = (paid.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Installment $paid of $total",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text =
                if (remainingCount == 0) "Completed!"
                else "$remainingCount left (${CurrencyFormatter.formatPesoCompact(remainingCount * bill.amountCentavos)})",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          LinearProgressIndicator(
            progress = { progress },
            color = swatch.chartFill,
            trackColor = swatch.pillBg,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          )
        }
      }

      // Action Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onHistoryClick,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = "Payment history for ${bill.title}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          if (bill.status == BillStatus.UPCOMING && bill.frequency != BillFrequency.ONE_TIME) {
            IconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSkipClick()
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("skip_bill_${bill.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Skip cycle for ${bill.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onTogglePauseClick()
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector =
                when (bill.status) {
                  BillStatus.UPCOMING -> Icons.Rounded.PauseCircleOutline
                  BillStatus.PAUSED -> Icons.Rounded.PlayCircleOutline
                  BillStatus.COMPLETED -> Icons.Rounded.CheckCircle
                },
              contentDescription =
                when (bill.status) {
                  BillStatus.UPCOMING -> "Pause ${bill.title}"
                  BillStatus.PAUSED -> "Resume ${bill.title}"
                  BillStatus.COMPLETED -> "Reopen ${bill.title}"
                },
              tint =
                if (bill.status == BillStatus.COMPLETED) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        if (bill.status == BillStatus.UPCOMING) {
          Button(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onPayClick()
            },
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.testTag("pay_bill_${bill.id}"),
          ) {
            Text(
              text = if (bill.isVariableAmount) "Enter & Pay" else "Mark Paid",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        } else if (bill.status == BillStatus.PAUSED) {
          FilledTonalButton(
            onClick = onTogglePauseClick,
            shape = RoundedCornerShape(14.dp),
          ) {
            Text("Resume")
          }
        } else {
          bill.lastPaidDateMillis?.let { paidDate ->
            Text(
              text = "Last paid ${PayCycleCalculator.formatShortDate(paidDate)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillEditorSheet(
  editingBill: Bill?,
  cards: List<BankCard>,
  categories: List<Category>,
  isLanternNight: Boolean = false,
  onDismiss: () -> Unit,
  onSaveBill: (Bill) -> Unit,
  onDeleteBill: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  val expenseCategories = remember(categories) { categories.filter { it.type == CategoryType.EXPENSE } }

  var title by remember { mutableStateOf(editingBill?.title ?: "") }
  var kind by remember { mutableStateOf(editingBill?.kind ?: BillKind.COMMON) }
  var amountText by remember {
    mutableStateOf(
      editingBill?.let { CurrencyFormatter.formatCentavosToInput(it.amountCentavos) } ?: ""
    )
  }
  var isVariable by remember { mutableStateOf(editingBill?.isVariableAmount ?: false) }
  var frequency by remember { mutableStateOf(editingBill?.frequency ?: BillFrequency.MONTHLY) }
  var dueDateMillis by remember {
    mutableStateOf(
      editingBill?.nextDueDateMillis ?: PayCycleCalculator.startOfDay(System.currentTimeMillis())
    )
  }
  var dueDayPrimary by remember {
    mutableIntStateOf(
      editingBill?.dueDayPrimary
        ?: Calendar.getInstance().apply { timeInMillis = dueDateMillis }.get(Calendar.DAY_OF_MONTH)
    )
  }
  var dueDaySecondary by remember { mutableIntStateOf(editingBill?.dueDaySecondary ?: 30) }
  var isEomSecondary by remember { mutableStateOf(editingBill?.isEndOfMonthSecondary ?: true) }
  var selectedCardId by remember { mutableStateOf(editingBill?.cardId ?: cards.firstOrNull()?.id) }
  var selectedCategoryId by remember {
    mutableStateOf(editingBill?.categoryId ?: expenseCategories.firstOrNull()?.id)
  }
  var remindDaysBefore by remember { mutableIntStateOf(editingBill?.remindDaysBefore ?: 3) }
  var totalInstallments by remember { mutableIntStateOf(editingBill?.totalInstallments ?: 12) }
  var paidInstallments by remember { mutableIntStateOf(editingBill?.paidInstallments ?: 0) }
  var iconKey by remember { mutableStateOf(editingBill?.iconKey?.toIconKey() ?: IconKey.RECEIPT) }
  var colorKey by remember {
    mutableStateOf(editingBill?.pastelColorKey?.toPastelColorKey() ?: PastelColorKey.SAGE_MIST)
  }
  var notes by remember { mutableStateOf(editingBill?.notes ?: "") }
  var showMoreOptions by remember { mutableStateOf(editingBill?.notes?.isNotBlank() == true) }
  var showDatePicker by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val orderedFrequencies = remember {
    listOf(
      BillFrequency.MONTHLY,
      BillFrequency.SEMI_MONTHLY,
      BillFrequency.ONE_TIME,
      BillFrequency.WEEKLY,
      BillFrequency.YEARLY,
    )
  }

  val selectedCardName = remember(cards, selectedCardId) { cards.firstOrNull { it.id == selectedCardId }?.name }
  val selectedCategoryName =
    remember(expenseCategories, selectedCategoryId) {
      expenseCategories.firstOrNull { it.id == selectedCategoryId }?.name
    }
  val remindLabel =
    when (remindDaysBefore) {
      0 -> "On due day"
      else -> "${remindDaysBefore}d reminder"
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
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Cozy Ghibli Atmospheric Crest
      val crestBrush =
        Brush.horizontalGradient(
          listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f),
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.48f),
          )
        )
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = 1.2.dp,
            color =
              if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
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
            GhibliSpiritMascot(isLanternNight = isLanternNight, modifier = Modifier.size(40.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (editingBill == null) "New Bill Envelope" else "Edit ${editingBill.title}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (isLanternNight) "Tuck a bill gently into your lantern ledger"
                  else "Keep utilities, subs & plans in quiet order",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (editingBill != null) {
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  onDeleteBill(editingBill.id)
                  onDismiss()
                },
                modifier =
                  Modifier.clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .minimumInteractiveComponentSize()
                    .testTag("delete_bill_button"),
              ) {
                Icon(
                  Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete bill",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }

      // Slim Quick-Fill Row (new bills only)
      if (editingBill == null) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Quick:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 2.dp),
          )
          billPresets.forEach { preset ->
            val selected = title == preset.title && kind == preset.kind
            Surface(
              shape = RoundedCornerShape(50),
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              border =
                BorderStroke(
                  width = 1.dp,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier =
                Modifier.heightIn(min = 34.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    title = preset.title
                    kind = preset.kind
                    isVariable = preset.isVariable
                    iconKey = preset.iconKey
                    colorKey = preset.colorKey
                    if (preset.defaultInstallments != null) {
                      totalInstallments = preset.defaultInstallments
                      paidInstallments = 0
                    }
                    expenseCategories
                      .firstOrNull { it.name.lowercase().contains(preset.categoryKeyword) }
                      ?.let { selectedCategoryId = it.id }
                    errorText = null
                  },
            ) {
              Text(
                text = preset.label,
                style = MaterialTheme.typography.labelMedium,
                color =
                  if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
          }
        }
      }

      // Single-Row 4-Tile Bill Kind Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BillKind.entries.forEach { k ->
          val selected = kind == k
          val kindIcon =
            when (k) {
              BillKind.COMMON -> Icons.AutoMirrored.Rounded.ReceiptLong
              BillKind.UTILITY -> Icons.Rounded.Bolt
              BillKind.SUBSCRIPTION -> Icons.Rounded.Autorenew
              BillKind.INSTALLMENT -> Icons.Rounded.CreditCard
            }
          val shortName =
            when (k) {
              BillKind.COMMON -> "Common"
              BillKind.UTILITY -> "Utility"
              BillKind.SUBSCRIPTION -> "Sub"
              BillKind.INSTALLMENT -> "Terms"
            }
          Surface(
            shape = RoundedCornerShape(16.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (selected) 1.3.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier =
              Modifier.weight(1f)
                .height(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  kind = k
                  if (k == BillKind.UTILITY && editingBill == null) {
                    isVariable = true
                    iconKey = IconKey.UTILITIES
                  } else if (k == BillKind.SUBSCRIPTION && editingBill == null) {
                    isVariable = false
                    iconKey = IconKey.SUBSCRIPTION
                  } else if (k == BillKind.INSTALLMENT && editingBill == null) {
                    isVariable = false
                    iconKey = IconKey.CARD
                    if (frequency == BillFrequency.ONE_TIME) frequency = BillFrequency.MONTHLY
                  } else if (k == BillKind.COMMON && editingBill == null) {
                    isVariable = false
                    iconKey = IconKey.RECEIPT
                  }
                }
                .testTag("bill_kind_${k.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = kindIcon,
                contentDescription = k.label,
                tint =
                  if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.height(3.dp))
              Text(
                text = shortName,
                style = MaterialTheme.typography.labelSmall,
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
      }

      // Unified Parchment Essentials Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = title,
            onValueChange = {
              title = it
              errorText = null
            },
            label = { Text("Bill Name") },
            placeholder = { Text("e.g. Meralco, House Rent, Netflix") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("bill_title_input"),
          )

          OutlinedTextField(
            value = amountText,
            onValueChange = {
              amountText = it
              errorText = null
            },
            label = {
              Text(
                when {
                  kind == BillKind.INSTALLMENT -> "Per-Term Payment (₱)"
                  isVariable -> "Estimated Amount (₱)"
                  else -> "Amount Due (₱)"
                }
              )
            },
            prefix = {
              Text(
                "₱ ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            },
            textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("bill_amount_input"),
          )

          // Clean Due Date Row
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { showDatePicker = true }
                .testTag("bill_due_date_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarMonth,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Due ${PayCycleCalculator.formatFullDate(dueDateMillis)}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "Change",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          // Single-Line Billing Frequency Strip
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            orderedFrequencies.forEach { freq ->
              FilterChip(
                selected = frequency == freq,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  frequency = freq
                },
                label = { Text(freq.label) },
              )
            }
          }

          // Clean Inline Variable Amount Switch
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Variable bill amount",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "Adjust exact amount each time you pay",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(checked = isVariable, onCheckedChange = { isVariable = it })
          }

          // Contextual Installment Terms
          AnimatedVisibility(visible = kind == BillKind.INSTALLMENT) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
              Text(
                text = "Installment Progress",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                BillCountStepper(
                  label = "Paid",
                  value = paidInstallments,
                  min = 0,
                  max = totalInstallments,
                  onChange = { paidInstallments = it },
                  modifier = Modifier.weight(1f),
                )
                BillCountStepper(
                  label = "Total Terms",
                  value = totalInstallments,
                  min = 1,
                  max = 120,
                  onChange = {
                    totalInstallments = it
                    if (paidInstallments > it) paidInstallments = it
                  },
                  modifier = Modifier.weight(1f),
                )
              }
              val parsedAmt = CurrencyFormatter.parsePesoToCentavos(amountText) ?: 0L
              val left = (totalInstallments - paidInstallments).coerceAtLeast(0)
              if (parsedAmt > 0L) {
                Text(
                  text = "$left term(s) left • Est. ${CurrencyFormatter.formatPeso(left * parsedAmt)}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }

          // Contextual Semi-Monthly Due Days
          AnimatedVisibility(visible = frequency == BillFrequency.SEMI_MONTHLY) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                BillCountStepper(
                  label = "1st Due Day",
                  value = dueDayPrimary,
                  min = 1,
                  max = 31,
                  onChange = { dueDayPrimary = it },
                  modifier = Modifier.weight(1f),
                )
                Column(modifier = Modifier.weight(1f)) {
                  BillCountStepper(
                    label = if (isEomSecondary) "2nd Day (EOM)" else "2nd Due Day",
                    value = dueDaySecondary,
                    min = 1,
                    max = 31,
                    onChange = {
                      dueDaySecondary = it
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
        }
      }

      // Calm Collapsible Optional Details Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  showMoreOptions = !showMoreOptions
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("bill_optional_details_toggle"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = "Wallet, Reminder & Envelope Tint",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              val summaryParts =
                listOfNotNull(
                  selectedCardName ?: "Ask on pay",
                  remindLabel,
                  selectedCategoryName,
                  if (notes.isNotBlank()) "Note added" else null,
                )
              Text(
                text = summaryParts.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = if (showMoreOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = if (showMoreOptions) "Hide extra options" else "Show extra options",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          AnimatedVisibility(visible = showMoreOptions) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

              if (cards.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("Default Wallet", style = MaterialTheme.typography.labelLarge)
                  Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    FilterChip(
                      selected = selectedCardId == null,
                      onClick = { selectedCardId = null },
                      label = { Text("Ask when paying") },
                    )
                    cards.forEach { card ->
                      FilterChip(
                        selected = selectedCardId == card.id,
                        onClick = { selectedCardId = card.id },
                        label = { Text(card.name) },
                      )
                    }
                  }
                }
              }

              if (expenseCategories.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("Category", style = MaterialTheme.typography.labelLarge)
                  Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    expenseCategories.forEach { cat ->
                      FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                        label = { Text(cat.name) },
                      )
                    }
                  }
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Remind Me", style = MaterialTheme.typography.labelLarge)
                Row(
                  modifier = Modifier.horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  listOf(0 to "On Due Day", 1 to "1d before", 3 to "3d before", 7 to "7d before").forEach {
                    (days, label) ->
                    FilterChip(
                      selected = remindDaysBefore == days,
                      onClick = { remindDaysBefore = days },
                      label = { Text(label) },
                    )
                  }
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Envelope Tint", style = MaterialTheme.typography.labelLarge)
                Row(
                  modifier = Modifier.horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        Icon(
                          Icons.Rounded.Check,
                          contentDescription = key.label,
                          tint = swatch.pillInk,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                  }
                }
              }

              OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Account / Reference Note (Optional)") },
                placeholder = { Text("e.g. CAN #1029-4821") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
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

      Button(
        onClick = {
          if (title.isBlank()) {
            errorText = "Please enter a bill name."
            return@Button
          }
          val amt = CurrencyFormatter.parsePesoToCentavos(amountText)
          if (amt == null || amt <= 0L) {
            errorText = "Please enter a valid Peso amount greater than 0."
            return@Button
          }
          val dueCal = Calendar.getInstance().apply { timeInMillis = dueDateMillis }
          val resolvedPrimaryDay =
            if (frequency == BillFrequency.MONTHLY || frequency == BillFrequency.YEARLY) {
              dueCal.get(Calendar.DAY_OF_MONTH)
            } else {
              dueDayPrimary
            }
          val isCompletedInstallment =
            kind == BillKind.INSTALLMENT && paidInstallments >= totalInstallments
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onSaveBill(
            Bill(
              id = editingBill?.id ?: 0L,
              title = title.trim(),
              kind = kind,
              amountCentavos = amt,
              lastPaidAmountCentavos = editingBill?.lastPaidAmountCentavos,
              isVariableAmount = isVariable,
              frequency = frequency,
              dueDayPrimary = resolvedPrimaryDay,
              dueDaySecondary = if (frequency == BillFrequency.SEMI_MONTHLY) dueDaySecondary else null,
              isEndOfMonthSecondary = isEomSecondary,
              nextDueDateMillis = PayCycleCalculator.startOfDay(dueDateMillis),
              lastPaidDateMillis = editingBill?.lastPaidDateMillis,
              cardId = selectedCardId,
              categoryId = selectedCategoryId,
              remindDaysBefore = remindDaysBefore,
              totalInstallments = if (kind == BillKind.INSTALLMENT) totalInstallments else null,
              paidInstallments = if (kind == BillKind.INSTALLMENT) paidInstallments else 0,
              iconKey = iconKey.name,
              pastelColorKey = colorKey.name,
              status =
                if (isCompletedInstallment) BillStatus.COMPLETED
                else if (editingBill?.status == BillStatus.PAUSED) BillStatus.PAUSED
                else BillStatus.UPCOMING,
              notes = notes.trim(),
              createdAtMillis = editingBill?.createdAtMillis ?: System.currentTimeMillis(),
            )
          )
          onDismiss()
        },
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_bill_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (editingBill == null) "Save to Ledger" else "Update Bill",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueDateMillis)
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
                  timeInMillis = dueDateMillis
                  set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                  set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                  set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                }
              dueDateMillis = PayCycleCalculator.startOfDay(localCal.timeInMillis)
              dueDayPrimary = localCal.get(Calendar.DAY_OF_MONTH)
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
fun PayBillSheet(
  bill: Bill,
  cards: List<BankCard>,
  onDismiss: () -> Unit,
  onConfirmPay: (cardId: Long, actualAmountCentavos: Long, paidAtMillis: Long, note: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  val swatch = bill.pastelColorKey.toPastelColorKey().toSwatch()

  var amountText by remember {
    mutableStateOf(CurrencyFormatter.formatCentavosToInput(bill.amountCentavos))
  }
  var selectedCardId by remember { mutableStateOf(bill.cardId ?: cards.firstOrNull()?.id) }
  var paidAtMillis by remember { mutableStateOf(System.currentTimeMillis()) }
  var note by remember { mutableStateOf("") }
  var showDatePicker by remember { mutableStateOf(false) }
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
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = swatch.pillBg,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = bill.iconKey.toIconKey().vector,
              contentDescription = null,
              tint = swatch.pillInk,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Pay ${bill.title}",
              style = MaterialTheme.typography.titleMedium,
              color = swatch.pillInk,
            )
            val subtitle =
              when {
                bill.kind == BillKind.INSTALLMENT && bill.totalInstallments != null ->
                  "Recording installment ${bill.paidInstallments + 1} of ${bill.totalInstallments}"
                bill.isVariableAmount -> "Variable bill — adjust to your final statement amount"
                else -> "Due ${PayCycleCalculator.formatFullDate(bill.nextDueDateMillis)}"
              }
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = swatch.pillInk.copy(alpha = 0.85f),
            )
          }
        }
      }

      OutlinedTextField(
        value = amountText,
        onValueChange = {
          amountText = it
          errorText = null
        },
        label = { Text(if (bill.isVariableAmount) "Actual Bill Amount (₱)" else "Payment Amount (₱)") },
        prefix = { Text("₱ ", fontWeight = FontWeight.Bold) },
        supportingText =
          bill.lastPaidAmountCentavos?.let { last ->
            { Text("Last paid: ${CurrencyFormatter.formatPeso(last)}") }
          },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("pay_bill_amount_input"),
      )

      if (cards.isEmpty()) {
        Text(
          text = "Please add a wallet or card first in the Wallets tab.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      } else {
        Text("Pay From Wallet", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          cards.forEach { card ->
            FilterChip(
              selected = selectedCardId == card.id,
              onClick = { selectedCardId = card.id },
              label = {
                Text("${card.name} (${CurrencyFormatter.formatPesoCompact(card.balanceCentavos)})")
              },
            )
          }
        }
      }

      OutlinedButton(
        onClick = { showDatePicker = true },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Payment Date: ${PayCycleCalculator.formatFullDate(paidAtMillis)}")
      }

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note / Reference (Optional)") },
        placeholder = { Text("e.g. Paid via GCash, Ref #1234") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      if (errorText != null) {
        Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }

      val parsedPreview = CurrencyFormatter.parsePesoToCentavos(amountText)
      Button(
        onClick = {
          val centavos = CurrencyFormatter.parsePesoToCentavos(amountText)
          val cardId = selectedCardId
          if (centavos == null || centavos <= 0L) {
            errorText = "Enter a valid payment amount."
            return@Button
          }
          if (cardId == null) {
            errorText = "Select a wallet to pay from."
            return@Button
          }
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onConfirmPay(cardId, centavos, paidAtMillis, note)
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_pay_bill_button"),
      ) {
        Text(
          text =
            if (parsedPreview != null && parsedPreview > 0L)
              "Pay ${CurrencyFormatter.formatPeso(parsedPreview)} & Log Expense"
            else "Confirm Payment",
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = paidAtMillis)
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
                  timeInMillis = paidAtMillis
                  set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                  set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                  set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                }
              paidAtMillis = localCal.timeInMillis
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

@Composable
fun BillHistoryDialog(
  bill: Bill,
  transactions: List<LedgerTransaction>,
  cards: List<BankCard>,
  onDismiss: () -> Unit,
) {
  val billTxs = remember(transactions, bill.id) { transactions.filter { it.billId == bill.id } }
  val cardMap = remember(cards) { cards.associateBy { it.id } }
  val totalPaid = remember(billTxs) { billTxs.sumOf { it.amountCentavos } }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("${bill.title} History", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (bill.notes.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = bill.notes,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
        if (billTxs.isEmpty()) {
          Text(
            text = "No payments logged for this bill yet. Tap Mark Paid when you pay it to build a history.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Text(
            text = "${billTxs.size} payment(s) • Total ${CurrencyFormatter.formatPeso(totalPaid)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          billTxs.forEachIndexed { idx, tx ->
            if (idx > 0) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = PayCycleCalculator.formatFullDate(tx.timestampMillis),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text =
                    listOfNotNull(
                      cardMap[tx.cardId]?.name,
                      tx.note.takeIf { it.isNotBlank() },
                    ).joinToString(" • "),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Text(
                text = CurrencyFormatter.formatPeso(tx.amountCentavos),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@Composable
private fun BillCountStepper(
  label: String,
  value: Int,
  min: Int,
  max: Int,
  onChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = { onChange((value - 1).coerceAtLeast(min)) },
          modifier = Modifier.size(36.dp),
        ) {
          Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(18.dp))
        }
        Text(
          text = value.toString(),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        IconButton(
          onClick = { onChange((value + 1).coerceAtMost(max)) },
          modifier = Modifier.size(36.dp),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "Increase $label", modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}
