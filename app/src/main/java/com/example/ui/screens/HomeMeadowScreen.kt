package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Bill
import com.example.data.model.CardType
import com.example.data.model.LedgerTransaction
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.domain.PayCycleCalculator
import com.example.ui.BudgetUiState
import com.example.ui.components.HomeEmptyLedgerCard
import com.example.ui.components.HomeGoalsGardenStrip
import com.example.ui.components.HomePlantFirstGoalCard
import com.example.ui.components.MeadowActionHearth
import com.example.ui.components.MeadowHeroSanctuaryCard
import com.example.ui.components.PendingRecurringBanner
import com.example.ui.components.SectionHeading
import com.example.ui.components.SpiritWhisperBanner
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.UpcomingBillsSpotlightCard

@Composable
fun HomeMeadowScreen(
  uiState: BudgetUiState,
  onDepositClick: () -> Unit,
  onExpenseClick: () -> Unit,
  onTransferClick: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onScheduleClick: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onAddCardClick: () -> Unit,
  onOpenPaydaySettings: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onToggleDarkMode: (Boolean) -> Unit,
  onTransactionClick: (LedgerTransaction) -> Unit,
  @Suppress("UNUSED_PARAMETER") onGoalClick: (SavingsGoal) -> Unit,
  onAddGoal: () -> Unit,
  onOpenGoals: () -> Unit,
  onOpenWallets: () -> Unit,
  onOpenBills: () -> Unit,
  onAddBill: () -> Unit,
  onPayBill: (Bill) -> Unit,
  onPostRecurring: (Long) -> Unit,
  onSkipRecurring: (Long) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onTypeFilterChange: (TransactionType?) -> Unit,
  onCardFilterChange: (Long?) -> Unit,
  onClearFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val categoryMap = remember(uiState.categories) { uiState.categories.associateBy { it.id } }
  val cardMap = remember(uiState.cards) { uiState.cards.associateBy { it.id } }
  val goalMap = remember(uiState.goals) { uiState.goals.associateBy { it.id } }
  var showSearchAndFilter by remember { mutableStateOf(false) }
  val haptics = LocalHapticFeedback.current

  val hasBankCard = remember(uiState.cards) { uiState.cards.any { it.cardType != CardType.CASH } }
  val groupedTransactions =
    remember(uiState.filteredTransactions) {
      uiState.filteredTransactions.groupBy {
        PayCycleCalculator.formatDayGroupHeader(it.timestampMillis)
      }
    }

  val isLanternNight = uiState.payCycleConfig.darkModeEnabled
  val dayMoment = remember { PayCycleCalculator.currentDayMoment() }
  val lastSalaryTx = remember(uiState.transactions) { uiState.transactions.firstOrNull { it.isPaycheck } }
  val spiritWhispers =
    remember(
      uiState.todayExpenseCentavos,
      uiState.thisMonthExpenseCentavos,
      uiState.payCycleConfig.showPaydayCountdown,
      uiState.payCycleConfig.monthlyBudgetCentavos,
      uiState.payCycleWindow.daysUntilNextPayday,
      uiState.payCycleWindow.nextPaydayLabel,
      uiState.cashBalanceCentavos,
      uiState.bankCardsBalanceCentavos,
      hasBankCard,
      isLanternNight,
      dayMoment,
      lastSalaryTx,
      uiState.goals.size,
    ) {
      buildList {
        add(if (isLanternNight) dayMoment.lanternWhisper else dayMoment.meadowWhisper)
        add(
          "Today's pace: ${CurrencyFormatter.formatPeso(uiState.todayExpenseCentavos)} spent • ${CurrencyFormatter.formatPesoCompact(uiState.thisMonthExpenseCentavos)} this month."
        )
        if (uiState.goals.isEmpty()) {
          add("Your garden awaits — plant a sunflower, sakura tree, or lotus goal!")
        }
        val monthlyCap = uiState.payCycleConfig.monthlyBudgetCentavos
        if (monthlyCap > 0L) {
          val monthSpent = uiState.analyticsSnapshot.thisMonthExpenseCentavos
          val pct = ((monthSpent.toFloat() / monthlyCap.toFloat()) * 100f).toInt()
          if (monthSpent <= monthlyCap) {
            add(
              "Monthly guide: ${CurrencyFormatter.formatPesoCompact(monthSpent)} of ${CurrencyFormatter.formatPesoCompact(monthlyCap)} ($pct%) spent."
            )
          } else {
            add(
              "Gentle check: ${CurrencyFormatter.formatPesoCompact(monthSpent)} spent vs ${CurrencyFormatter.formatPesoCompact(monthlyCap)} monthly guide."
            )
          }
        }
        if (uiState.payCycleConfig.showPaydayCountdown) {
          add(
            if (uiState.payCycleWindow.daysUntilNextPayday == 0)
              "Happy payday! Tap Add to log your salary pay."
            else
              "${uiState.payCycleWindow.daysUntilNextPayday} day(s) until ${uiState.payCycleWindow.nextPaydayLabel}."
          )
        } else if (lastSalaryTx != null) {
          add(
            "Last salary logged: ${CurrencyFormatter.formatPesoCompact(lastSalaryTx.amountCentavos)} on ${PayCycleCalculator.formatShortDate(lastSalaryTx.timestampMillis)}."
          )
        } else {
          add("Got paid? Tap Add to log your Salary Pay and split to goals.")
        }
        if (!hasBankCard) {
          add("Tip: Add Maya, MariBank, GoTyme, or bank cards anytime in the Wallets tab.")
        } else {
          add(
            "Cash ${CurrencyFormatter.formatPesoCompact(uiState.cashBalanceCentavos)} • Cards ${CurrencyFormatter.formatPesoCompact(uiState.bankCardsBalanceCentavos)}"
          )
        }
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Calm Scenic Hero Card
      item {
        MeadowHeroSanctuaryCard(
          uiState = uiState,
          lastSalaryTx = lastSalaryTx,
          isLanternNight = isLanternNight,
          onOpenPaydaySettings = onOpenPaydaySettings,
          onDepositClick = onDepositClick,
          onOpenWallets = onOpenWallets,
          onOpenBills = onOpenBills,
        )
      }

      // 2. Cozy 4-Tile Action Hearth (Add • Spend • Transfer • Bills -> opens Add Bill)
      item {
        MeadowActionHearth(
          isLanternNight = isLanternNight,
          hasUrgentBills = uiState.urgentBills.isNotEmpty(),
          onDepositClick = onDepositClick,
          onExpenseClick = onExpenseClick,
          onTransferClick = onTransferClick,
          onAddBillClick = onAddBill,
        )
      }

      // 3. Poko's Meadow / Lantern Whisper
      item {
        SpiritWhisperBanner(
          isLanternNight = isLanternNight,
          whispers = spiritWhispers,
        )
      }

      // 4. Pending Recurring Confirmation
      if (uiState.pendingConfirmationRules.isNotEmpty()) {
        item {
          PendingRecurringBanner(
            rules = uiState.pendingConfirmationRules,
            onPost = onPostRecurring,
            onSkip = onSkipRecurring,
          )
        }
      }

      // 5. Urgent Bills Spotlight (only shown when bills are actually due soon)
      if (uiState.urgentBills.isNotEmpty()) {
        item {
          UpcomingBillsSpotlightCard(
            bills = uiState.urgentBills,
            onPayBill = onPayBill,
            onSeeAll = onOpenBills,
          )
        }
      }

      // 6. Savings Garden (Plant a Goal when empty, or live animated plant strip when populated)
      if (uiState.goals.isEmpty()) {
        item {
          HomePlantFirstGoalCard(
            isLanternNight = isLanternNight,
            onPlantGoal = onAddGoal,
          )
        }
      } else {
        item {
          HomeGoalsGardenStrip(
            goals = uiState.goals,
            isLanternNight = isLanternNight,
            onOpenGoals = onOpenGoals,
          )
        }
      }

      // 7. Recent Activity Header & Search/Filters
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeading(
            title = "Recent Activity",
            subtitle = "${uiState.filteredTransactions.size} entry(ies)",
          )
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            IconButton(
              onClick = { showSearchAndFilter = !showSearchAndFilter },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_search_button"),
            ) {
              Icon(
                imageVector = if (showSearchAndFilter) Icons.Rounded.Close else Icons.Rounded.Search,
                contentDescription = if (showSearchAndFilter) "Hide search & filters" else "Search & filter transactions",
              )
            }
          }
        }

        AnimatedVisibility(visible = showSearchAndFilter) {
          Column(
            modifier = Modifier.padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = uiState.ledgerFilter.searchQuery,
              onValueChange = onSearchQueryChange,
              placeholder = { Text("Search notes, cash, cards, or categories...") },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
              trailingIcon = {
                if (uiState.ledgerFilter.searchQuery.isNotBlank()) {
                  IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("ledger_search_input"),
            )

            if (uiState.transactions.isNotEmpty()) {
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected =
                    uiState.ledgerFilter.selectedType == null &&
                      uiState.ledgerFilter.selectedCardId == null,
                  onClick = onClearFilters,
                  label = { Text("All") },
                )
                FilterChip(
                  selected = uiState.ledgerFilter.selectedType == TransactionType.EXPENSE,
                  onClick = {
                    onTypeFilterChange(
                      if (uiState.ledgerFilter.selectedType == TransactionType.EXPENSE) null
                      else TransactionType.EXPENSE
                    )
                  },
                  label = { Text("Spend") },
                )
                FilterChip(
                  selected = uiState.ledgerFilter.selectedType == TransactionType.INCOME,
                  onClick = {
                    onTypeFilterChange(
                      if (uiState.ledgerFilter.selectedType == TransactionType.INCOME) null
                      else TransactionType.INCOME
                    )
                  },
                  label = { Text("Added") },
                )
                uiState.cards.forEach { card ->
                  FilterChip(
                    selected = uiState.ledgerFilter.selectedCardId == card.id,
                    onClick = {
                      onCardFilterChange(
                        if (uiState.ledgerFilter.selectedCardId == card.id) null else card.id
                      )
                    },
                    label = { Text(card.name) },
                  )
                }
              }
            }
          }
        }
      }

      if (groupedTransactions.isEmpty()) {
        val hasActiveFilters =
          uiState.ledgerFilter.searchQuery.isNotBlank() ||
            uiState.ledgerFilter.selectedCardId != null ||
            uiState.ledgerFilter.selectedType != null ||
            uiState.ledgerFilter.selectedCategoryId != null
        item {
          HomeEmptyLedgerCard(
            isLanternNight = isLanternNight,
            hasActiveFilters = hasActiveFilters,
            onClearFilters = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onClearFilters()
            },
          )
        }
      } else {
        groupedTransactions.forEach { (dateLabel, txs) ->
          item(key = "header_$dateLabel") {
            Text(
              text = dateLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          itemsIndexed(items = txs, key = { _, tx -> tx.id }) { idx, tx ->
            StaggeredEntrance(index = idx) {
              TransactionRowCard(
                transaction = tx,
                category = tx.categoryId?.let { categoryMap[it] },
                fromCard = cardMap[tx.cardId],
                toCard = tx.toCardId?.let { cardMap[it] },
                goalName = tx.goalId?.let { goalMap[it]?.name },
                onClick = { onTransactionClick(tx) },
              )
            }
          }
        }
      }
    }
  }
}
