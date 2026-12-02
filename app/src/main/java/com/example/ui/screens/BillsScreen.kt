package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Bill
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.RecurringRule
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.ui.BudgetUiState
import com.example.ui.components.BillCardItem
import com.example.ui.components.BreathingContainer
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.SectionHeading
import com.example.ui.components.StaggeredEntrance

private enum class BillFilterOption(val label: String) {
  ALL("All"),
  COMMON("Common"),
  UTILITY("Utilities"),
  SUBSCRIPTION("Subscriptions"),
  INSTALLMENT("Installments"),
  DONE("Paid / Paused"),
}

@Composable
fun BillsScreen(
  uiState: BudgetUiState,
  onAddBill: () -> Unit,
  onEditBill: (Bill) -> Unit,
  onPayBill: (Bill) -> Unit,
  onSkipBill: (Long) -> Unit,
  onToggleBillPaused: (Long) -> Unit,
  onShowBillHistory: (Bill) -> Unit,
  onAddRecurring: () -> Unit,
  onEditRecurring: (RecurringRule) -> Unit,
  onToggleRecurringActive: (Long) -> Unit,
  onPostRecurringNow: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardMap = remember(uiState.cards) { uiState.cards.associateBy { it.id } }
  val categoryMap = remember(uiState.categories) { uiState.categories.associateBy { it.id } }
  val haptics = LocalHapticFeedback.current
  val isLanternNight = uiState.payCycleConfig.darkModeEnabled
  var billFilter by remember { mutableStateOf(BillFilterOption.ALL) }

  val upcomingBills = remember(uiState.bills) { uiState.bills.filter { it.status == BillStatus.UPCOMING } }
  val filteredBills =
    remember(uiState.bills, billFilter) {
      when (billFilter) {
        BillFilterOption.ALL -> uiState.bills
        BillFilterOption.COMMON -> uiState.bills.filter { it.kind == BillKind.COMMON }
        BillFilterOption.UTILITY -> uiState.bills.filter { it.kind == BillKind.UTILITY }
        BillFilterOption.SUBSCRIPTION -> uiState.bills.filter { it.kind == BillKind.SUBSCRIPTION }
        BillFilterOption.INSTALLMENT -> uiState.bills.filter { it.kind == BillKind.INSTALLMENT }
        BillFilterOption.DONE -> uiState.bills.filter { it.status != BillStatus.UPCOMING }
      }
    }

  val urgentBills =
    remember(filteredBills) {
      filteredBills.filter {
        it.status == BillStatus.UPCOMING && PayCycleCalculator.daysUntilDue(it.nextDueDateMillis) <= 3
      }
    }
  val thisCycleBills =
    remember(filteredBills, uiState.payCycleWindow.nextPaydayMillis) {
      filteredBills.filter {
        it.status == BillStatus.UPCOMING &&
          PayCycleCalculator.daysUntilDue(it.nextDueDateMillis) > 3 &&
          it.nextDueDateMillis <= uiState.payCycleWindow.nextPaydayMillis
      }
    }
  val laterBills =
    remember(filteredBills, uiState.payCycleWindow.nextPaydayMillis) {
      filteredBills.filter {
        it.status == BillStatus.UPCOMING &&
          PayCycleCalculator.daysUntilDue(it.nextDueDateMillis) > 3 &&
          it.nextDueDateMillis > uiState.payCycleWindow.nextPaydayMillis
      }
    }
  val inactiveOrDoneBills =
    remember(filteredBills) { filteredBills.filter { it.status != BillStatus.UPCOMING } }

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
            title = "Bills & Subscriptions",
            subtitle = "${upcomingBills.size} upcoming • ${uiState.recurringRules.count { it.isActive }} auto-schedule(s)",
          )
          Button(
            onClick = onAddBill,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.testTag("add_bill_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Bill")
          }
        }
      }

      // Cozy Illustrated Ghibli Bills Summary Header Card
      item {
        val totalUpcomingAll = remember(upcomingBills) { upcomingBills.sumOf { it.amountCentavos } }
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
              Box(modifier = Modifier.fillMaxWidth().height(112.dp)) {
                Image(
                  painter = painterResource(id = R.drawable.img_bills_ledger),
                  contentDescription =
                    "Sunlit wooden desk with tied paper envelopes, open ledger notebook, brass clock, and teacup",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(34.dp)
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
              }
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                BillOverviewPill(
                  label = "Before Payday",
                  value = CurrencyFormatter.formatPesoCompact(uiState.upcomingBillsBeforePaydayCentavos),
                  containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                  contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                  modifier = Modifier.weight(1f),
                )
                BillOverviewPill(
                  label = "Paid This Cycle",
                  value = CurrencyFormatter.formatPesoCompact(uiState.paidBillsThisCycleCentavos),
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.weight(1f),
                )
                BillOverviewPill(
                  label = "All Upcoming",
                  value = CurrencyFormatter.formatPesoCompact(totalUpcomingAll),
                  containerColor = MaterialTheme.colorScheme.secondaryContainer,
                  contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Kind Filter Chips
      item {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BillFilterOption.entries.forEach { option ->
            FilterChip(
              selected = billFilter == option,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                billFilter = option
              },
              label = { Text(option.label) },
              modifier = Modifier.testTag("bill_filter_${option.name.lowercase()}"),
            )
          }
        }
      }

      if (filteredBills.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.ReceiptLong,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(28.dp),
                )
              }
              Text(
                text =
                  if (uiState.bills.isEmpty()) "Keep every bill in one calm place"
                  else "No ${billFilter.label.lowercase()} bills",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  if (uiState.bills.isEmpty())
                    "Track rent, variable utility bills, subscriptions, and monthly installments with due-date reminders."
                  else "Try switching filters or add a new bill.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(onClick = onAddBill, shape = RoundedCornerShape(16.dp)) {
                Text("Add Bill")
              }
            }
          }
        }
      } else {
        if (urgentBills.isNotEmpty()) {
          item {
            Text(
              text = "Overdue & Due Soon",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.error,
            )
          }
          itemsIndexed(items = urgentBills, key = { _, b -> "urgent_${b.id}" }) { idx, bill ->
            StaggeredEntrance(index = idx) {
              BillCardItem(
                bill = bill,
                cardName = bill.cardId?.let { cardMap[it]?.name },
                categoryName = bill.categoryId?.let { categoryMap[it]?.name },
                onPayClick = { onPayBill(bill) },
                onEditClick = { onEditBill(bill) },
                onSkipClick = { onSkipBill(bill.id) },
                onTogglePauseClick = { onToggleBillPaused(bill.id) },
                onHistoryClick = { onShowBillHistory(bill) },
              )
            }
          }
        }

        if (thisCycleBills.isNotEmpty()) {
          item {
            Text(
              text = "Due Before Next Payday (${uiState.payCycleWindow.nextPaydayLabel})",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          itemsIndexed(items = thisCycleBills, key = { _, b -> "cycle_${b.id}" }) { idx, bill ->
            StaggeredEntrance(index = idx) {
              BillCardItem(
                bill = bill,
                cardName = bill.cardId?.let { cardMap[it]?.name },
                categoryName = bill.categoryId?.let { categoryMap[it]?.name },
                onPayClick = { onPayBill(bill) },
                onEditClick = { onEditBill(bill) },
                onSkipClick = { onSkipBill(bill.id) },
                onTogglePauseClick = { onToggleBillPaused(bill.id) },
                onHistoryClick = { onShowBillHistory(bill) },
              )
            }
          }
        }

        if (laterBills.isNotEmpty()) {
          item {
            Text(
              text = "Upcoming Later",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          itemsIndexed(items = laterBills, key = { _, b -> "later_${b.id}" }) { idx, bill ->
            StaggeredEntrance(index = idx) {
              BillCardItem(
                bill = bill,
                cardName = bill.cardId?.let { cardMap[it]?.name },
                categoryName = bill.categoryId?.let { categoryMap[it]?.name },
                onPayClick = { onPayBill(bill) },
                onEditClick = { onEditBill(bill) },
                onSkipClick = { onSkipBill(bill.id) },
                onTogglePauseClick = { onToggleBillPaused(bill.id) },
                onHistoryClick = { onShowBillHistory(bill) },
              )
            }
          }
        }

        if (inactiveOrDoneBills.isNotEmpty()) {
          item {
            Text(
              text = "Paused & Completed",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          itemsIndexed(items = inactiveOrDoneBills, key = { _, b -> "done_${b.id}" }) { idx, bill ->
            StaggeredEntrance(index = idx) {
              BillCardItem(
                bill = bill,
                cardName = bill.cardId?.let { cardMap[it]?.name },
                categoryName = bill.categoryId?.let { categoryMap[it]?.name },
                onPayClick = { onPayBill(bill) },
                onEditClick = { onEditBill(bill) },
                onSkipClick = { onSkipBill(bill.id) },
                onTogglePauseClick = { onToggleBillPaused(bill.id) },
                onHistoryClick = { onShowBillHistory(bill) },
              )
            }
          }
        }
      }

      // Auto-Post Paycheck & Recurring Rules section
      item {
        Spacer(Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Autorenew,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Auto-Paycheck & Schedules (${uiState.recurringRules.size})",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          OutlinedButton(
            onClick = onAddRecurring,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("add_recurring_rule_button"),
          ) {
            Text("+ Schedule")
          }
        }
      }

      if (uiState.recurringRules.isNotEmpty()) {
        itemsIndexed(items = uiState.recurringRules, key = { _, r -> "rule_${r.id}" }) { idx, rule ->
          val cardName = cardMap[rule.cardId]?.name ?: "Wallet"
          val amountColor =
            if (rule.type == TransactionType.INCOME) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
          StaggeredEntrance(index = idx) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(20.dp))
                  .clickable { onEditRecurring(rule) }
                  .testTag("recurring_item_${rule.id}"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(rule.title, style = MaterialTheme.typography.titleSmall)
                  Text(
                    text =
                      "${rule.frequency.label} • $cardName • ${PayCycleCalculator.formatShortDate(rule.nextDueDateMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text =
                      "${if (rule.type == TransactionType.INCOME) "+" else "-"}${CurrencyFormatter.formatPeso(rule.amountCentavos)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                  )
                }
                IconButton(
                  onClick = { onPostRecurringNow(rule.id) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("post_now_rule_${rule.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Post ${rule.title} now",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
                Switch(
                  checked = rule.isActive,
                  onCheckedChange = { onToggleRecurringActive(rule.id) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BillOverviewPill(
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
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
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
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
