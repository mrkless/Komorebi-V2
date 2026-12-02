package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LedgerTransaction
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.domain.PayCycleCalculator
import com.example.notifications.BudgetNotificationManager
import com.example.ui.components.BankCardEditorSheet
import com.example.ui.components.BillEditorSheet
import com.example.ui.components.BillHistoryDialog
import com.example.ui.components.CategoryEditorDialog
import com.example.ui.components.CategoryManagerSheet
import com.example.ui.components.GoalContributionDialog
import com.example.ui.components.HarvestGoalDialog
import com.example.ui.components.KomorebiCelebrationBurst
import com.example.ui.components.LanternLampGlowBackdrop
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.PayBillSheet
import com.example.ui.components.PayCycleSettingsSheet
import com.example.ui.components.PokoToastPill
import com.example.ui.components.RecurringRuleEditorSheet
import com.example.ui.components.SavingsGoalEditorSheet
import com.example.ui.components.SwingingLanternToggle
import com.example.ui.components.TransactionEntrySheet
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.CardsWalletScreen
import com.example.ui.screens.HomeMeadowScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.KomorebiBudgetTheme
import kotlinx.coroutines.delay

private enum class TopTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val isCenterHome: Boolean = false,
) {
  CARDS("cards", "Wallets", Icons.Rounded.CreditCard, Icons.Outlined.CreditCard),
  BILLS("bills", "Bills", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
  HOME("home", "Meadow", Icons.Rounded.Home, Icons.Outlined.Home, isCenterHome = true),
  GOALS("sanctuary", "Goals", Icons.Rounded.Spa, Icons.Outlined.Spa),
  INSIGHTS("insights", "Insights", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
}

private data class TxSheetRequest(
  val initialType: TransactionType = TransactionType.EXPENSE,
  val preselectedCardId: Long? = null,
  val editingTransaction: LedgerTransaction? = null,
)

@Composable
fun KomorebiApp(viewModel: BudgetViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: TopTab.HOME.route

  var activeToast by remember { mutableStateOf<KomorebiToastEvent?>(null) }
  var toastSequence by remember { mutableIntStateOf(0) }
  var celebrationBurstKey by remember { mutableIntStateOf(0) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.setNotificationsEnabled(granted)
    }

  val requestNotificationPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !BudgetNotificationManager.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.toastEvents.collect { event ->
      activeToast = event
      toastSequence++
      if (event.isCelebration) {
        celebrationBurstKey++
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
  }

  LaunchedEffect(toastSequence) {
    if (toastSequence > 0) {
      delay(if (activeToast?.canUndo == true) 4200L else 2700L)
      activeToast = null
    }
  }

  // Modal sheets & dialog states
  var txSheetRequest by remember { mutableStateOf<TxSheetRequest?>(null) }
  var cardEditorRequest by remember { mutableStateOf<Pair<Boolean, BankCard?>>(false to null) }
  var goalEditorRequest by remember { mutableStateOf<Pair<Boolean, SavingsGoal?>>(false to null) }
  var goalContributeTarget by remember { mutableStateOf<SavingsGoal?>(null) }
  var goalHarvestTarget by remember { mutableStateOf<SavingsGoal?>(null) }
  var recurringEditorRequest by remember {
    mutableStateOf<Pair<Boolean, RecurringRule?>>(false to null)
  }
  var billEditorRequest by remember { mutableStateOf<Pair<Boolean, Bill?>>(false to null) }
  var payBillTarget by remember { mutableStateOf<Bill?>(null) }
  var billHistoryTarget by remember { mutableStateOf<Bill?>(null) }
  var showPaydaySettings by remember { mutableStateOf(false) }
  var showCategoryManager by remember { mutableStateOf(false) }
  var categoryDialogRequest by remember {
    mutableStateOf<Triple<CategoryType, Category?, ((Long) -> Unit)?>>(
      Triple(CategoryType.EXPENSE, null, null)
    )
  }
  var showCategoryDialog by remember { mutableStateOf(false) }

  KomorebiBudgetTheme(darkTheme = uiState.payCycleConfig.darkModeEnabled) {
    when {
      uiState.isLoading -> {
        Box(
          modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }
      !uiState.payCycleConfig.onboardingDismissed -> {
        WelcomeScreen(
          initialConfig = uiState.payCycleConfig,
          onToggleDarkMode = viewModel::toggleDarkMode,
          onGetStarted = { updatedConfig ->
            viewModel.completeWelcomeSetup(updatedConfig)
          },
        )
      }
      else -> {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useNavRail = maxWidth >= 700.dp

          Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
              if (!useNavRail) {
                KomorebiBottomNavDock(
                  currentRoute = currentRoute,
                  urgentBillsCount = uiState.urgentBills.size,
                  isLanternNight = uiState.payCycleConfig.darkModeEnabled,
                  onSelectTab = { tab ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    navController.navigate(tab.route) {
                      popUpTo(TopTab.HOME.route) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                )
              }
            },
          ) { innerPadding ->
            val isLanternNight = uiState.payCycleConfig.darkModeEnabled
            val dayMoment = remember(currentRoute, isLanternNight) { PayCycleCalculator.currentDayMoment() }
            val backdropBrush =
              if (isLanternNight) {
                Brush.verticalGradient(
                  listOf(Color(0xFF0E1018), Color(0xFF171513), Color(0xFF231B14))
                )
              } else {
                Brush.verticalGradient(
                  listOf(Color(0xFFE0EFF5), Color(0xFFFBF7EE), Color(0xFFECF4E6))
                )
              }
            Box(
              modifier = Modifier.fillMaxSize().background(backdropBrush).padding(innerPadding)
            ) {
              LanternLampGlowBackdrop(isLanternNight = isLanternNight)
              MeadowFloatingMotes(isLanternNight = isLanternNight, modifier = Modifier.fillMaxSize())
              Column(modifier = Modifier.fillMaxSize()) {
                // Sticky Komorebi Top Bar across all tabs (Meadow, Wallets, Goals, Insights)
                Box(
                  modifier = Modifier.fillMaxWidth(),
                  contentAlignment = Alignment.Center,
                ) {
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(
                      modifier =
                        Modifier.clip(RoundedCornerShape(12.dp))
                          .clickable { showPaydaySettings = true }
                          .padding(end = 8.dp)
                    ) {
                      Text(
                        text = "Komorebi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                      )
                      Text(
                        text =
                          if (uiState.payCycleConfig.showPaydayCountdown) {
                            "${uiState.payCycleConfig.cycleType.label} • ${uiState.payCycleWindow.periodTitle}"
                          } else if (isLanternNight) {
                            dayMoment.lanternSubtitle
                          } else {
                            dayMoment.meadowSubtitle
                          },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }

                    Row(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      SwingingLanternToggle(
                        isLanternNight = isLanternNight,
                        onToggle = { viewModel.toggleDarkMode(!isLanternNight) },
                        testTag = "home_theme_toggle_button",
                      )
                      Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                      ) {
                        IconButton(
                          onClick = { showPaydaySettings = true },
                          modifier =
                            Modifier.minimumInteractiveComponentSize()
                              .testTag("open_payday_settings_button"),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Payday and notification settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                          )
                        }
                      }
                    }
                  }
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                      TopTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                          selected = selected,
                          onClick = {
                            navController.navigate(tab.route) {
                              popUpTo(TopTab.HOME.route) { saveState = true }
                              launchSingleTop = true
                              restoreState = true
                            }
                          },
                          icon = {
                            Icon(
                              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                              contentDescription = tab.label,
                            )
                          },
                          label = { Text(tab.label) },
                          modifier = Modifier.testTag("rail_tab_${tab.route}"),
                        )
                      }
                    }
                  }

                  NavHost(
                    navController = navController,
                    startDestination = TopTab.HOME.route,
                    modifier = Modifier.fillMaxSize(),
                  ) {
                  composable(TopTab.HOME.route) {
                    HomeMeadowScreen(
                      uiState = uiState,
                      onDepositClick = {
                        txSheetRequest = TxSheetRequest(initialType = TransactionType.INCOME)
                      },
                      onExpenseClick = {
                        txSheetRequest = TxSheetRequest(initialType = TransactionType.EXPENSE)
                      },
                      onTransferClick = {
                        txSheetRequest = TxSheetRequest(initialType = TransactionType.TRANSFER)
                      },
                      onScheduleClick = { recurringEditorRequest = true to null },
                      onAddCardClick = { cardEditorRequest = true to null },
                      onOpenPaydaySettings = { showPaydaySettings = true },
                      onToggleDarkMode = viewModel::toggleDarkMode,
                      onTransactionClick = { tx ->
                        txSheetRequest = TxSheetRequest(editingTransaction = tx)
                      },
                      onGoalClick = { goal -> goalContributeTarget = goal },
                      onAddGoal = { goalEditorRequest = true to null },
                      onOpenGoals = {
                        navController.navigate(TopTab.GOALS.route) {
                          popUpTo(TopTab.HOME.route) { saveState = true }
                          launchSingleTop = true
                          restoreState = true
                        }
                      },
                      onOpenWallets = {
                        navController.navigate(TopTab.CARDS.route) {
                          popUpTo(TopTab.HOME.route) { saveState = true }
                          launchSingleTop = true
                          restoreState = true
                        }
                      },
                      onOpenBills = {
                        navController.navigate(TopTab.BILLS.route) {
                          popUpTo(TopTab.HOME.route) { saveState = true }
                          launchSingleTop = true
                          restoreState = true
                        }
                      },
                      onAddBill = { billEditorRequest = true to null },
                      onPayBill = { bill -> payBillTarget = bill },
                      onPostRecurring = { viewModel.postRecurringNow(it) },
                      onSkipRecurring = { viewModel.skipRecurringCycle(it) },
                      onSearchQueryChange = viewModel::setSearchQuery,
                      onTypeFilterChange = viewModel::setTypeFilter,
                      onCardFilterChange = viewModel::setCardFilter,
                      onClearFilters = viewModel::clearLedgerFilters,
                    )
                  }

                  composable(TopTab.CARDS.route) {
                    CardsWalletScreen(
                      uiState = uiState,
                      onAddCard = { cardEditorRequest = true to null },
                      onEditCard = { card -> cardEditorRequest = true to card },
                      onDepositToCard = { card ->
                        txSheetRequest =
                          TxSheetRequest(
                            initialType = TransactionType.INCOME,
                            preselectedCardId = card.id,
                          )
                      },
                      onTransferFromCard = { card ->
                        txSheetRequest =
                          TxSheetRequest(
                            initialType = TransactionType.TRANSFER,
                            preselectedCardId = card.id,
                          )
                      },
                    )
                  }

                  composable(TopTab.BILLS.route) {
                    BillsScreen(
                      uiState = uiState,
                      onAddBill = { billEditorRequest = true to null },
                      onEditBill = { bill -> billEditorRequest = true to bill },
                      onPayBill = { bill -> payBillTarget = bill },
                      onSkipBill = viewModel::skipBillCycle,
                      onToggleBillPaused = viewModel::toggleBillPaused,
                      onShowBillHistory = { bill -> billHistoryTarget = bill },
                      onAddRecurring = { recurringEditorRequest = true to null },
                      onEditRecurring = { rule -> recurringEditorRequest = true to rule },
                      onToggleRecurringActive = viewModel::toggleRecurringRule,
                      onPostRecurringNow = viewModel::postRecurringNow,
                    )
                  }

                  composable(TopTab.GOALS.route) {
                    SanctuaryScreen(
                      uiState = uiState,
                      onAddGoal = { goalEditorRequest = true to null },
                      onEditGoal = { goal -> goalEditorRequest = true to goal },
                      onContributeGoal = { goal -> goalContributeTarget = goal },
                      onHarvestGoal = { goal -> goalHarvestTarget = goal },
                    )
                  }

                  composable(TopTab.INSIGHTS.route) {
                    InsightsScreen(
                      uiState = uiState,
                      onPeriodChange = viewModel::setAnalyticsPeriod,
                      onCardFilterChange = viewModel::setAnalyticsCardId,
                      onSetMonthlyBudget = viewModel::setMonthlyBudgetCentavos,
                    )
                  }
                }
              }
            }

            // Floating Poko Toast Pill + Celebratory Particle Burst
            KomorebiCelebrationBurst(
              triggerKey = celebrationBurstKey,
              isLanternNight = isLanternNight,
            )

            AnimatedVisibility(
              visible = activeToast != null,
              enter = fadeIn() + slideInVertically { it / 2 },
              exit = fadeOut() + slideOutVertically { it / 2 },
              modifier =
                Modifier.align(Alignment.BottomCenter)
                  .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
              activeToast?.let { toast ->
                PokoToastPill(
                  message = toast.message,
                  isCelebration = toast.isCelebration,
                  mood = toast.mood,
                  isLanternNight = isLanternNight,
                  onUndoClick =
                    if (toast.canUndo) {
                      {
                        viewModel.undoLastDelete()
                        activeToast = null
                      }
                    } else null,
                  modifier = Modifier.clickable { activeToast = null },
                )
              }
            }
          }
        }

          // Modal Sheets & Dialogs
          txSheetRequest?.let { req ->
            TransactionEntrySheet(
              initialType = req.initialType,
              preselectedCardId = req.preselectedCardId,
              editingTransaction = req.editingTransaction,
              cards = uiState.cards,
              categories = uiState.categories,
              goals = uiState.goals,
              isLanternNight = uiState.payCycleConfig.darkModeEnabled,
              onDismiss = { txSheetRequest = null },
              onSaveDeposit = { cardId, amt, catId, note, isPaycheck, timestampMillis, splits, deduct ->
                viewModel.recordDeposit(
                  cardId = cardId,
                  amountCentavos = amt,
                  categoryId = catId,
                  note = note,
                  isPaycheck = isPaycheck,
                  timestampMillis = timestampMillis,
                  goalSplits = splits,
                  deductSplitsFromCard = deduct,
                )
              },
              onSaveExpense = { cardId, amt, catId, note, timestampMillis ->
                viewModel.recordExpense(cardId, amt, catId, note, timestampMillis)
              },
              onSaveTransfer = { fromId, toId, amt, note, timestampMillis ->
                viewModel.recordTransfer(fromId, toId, amt, note, timestampMillis)
              },
              onUpdateTransaction = viewModel::updateTransaction,
              onDeleteTransaction = viewModel::deleteTransaction,
              onRequestNewCategory = { type, onCreated ->
                categoryDialogRequest = Triple(type, null, onCreated)
                showCategoryDialog = true
              },
              onRequestAddCard = { cardEditorRequest = true to null },
            )
          }

          if (cardEditorRequest.first) {
            BankCardEditorSheet(
              editingCard = cardEditorRequest.second,
              onDismiss = { cardEditorRequest = false to null },
              onSaveCard = viewModel::saveCard,
              onArchiveCard = viewModel::archiveCard,
            )
          }

          if (goalEditorRequest.first) {
            SavingsGoalEditorSheet(
              editingGoal = goalEditorRequest.second,
              cards = uiState.cards,
              isLanternNight = uiState.payCycleConfig.darkModeEnabled,
              onDismiss = { goalEditorRequest = false to null },
              onSaveGoal = viewModel::saveGoal,
              onDeleteGoal = viewModel::deleteGoal,
            )
          }

          goalContributeTarget?.let { goal ->
            GoalContributionDialog(
              goal = goal,
              cards = uiState.cards,
              isLanternNight = uiState.payCycleConfig.darkModeEnabled,
              onDismiss = { goalContributeTarget = null },
              onContribute = { cardId, amt, note ->
                viewModel.contributeToGoal(goal.id, cardId, amt, note)
              },
              onWithdraw = { cardId, amt, note ->
                viewModel.withdrawFromGoal(goal.id, cardId, amt, note)
              },
            )
          }

          goalHarvestTarget?.let { goal ->
            HarvestGoalDialog(
              goal = goal,
              cards = uiState.cards,
              isLanternNight = uiState.payCycleConfig.darkModeEnabled,
              onDismiss = { goalHarvestTarget = null },
              onHarvest = { cardId, amt, note, removeGoalAfter ->
                viewModel.harvestGoal(goal.id, cardId, amt, note, removeGoalAfter)
              },
            )
          }

          if (recurringEditorRequest.first) {
            RecurringRuleEditorSheet(
              editingRule = recurringEditorRequest.second,
              cards = uiState.cards,
              categories = uiState.categories,
              payCycleConfig = uiState.payCycleConfig,
              onDismiss = { recurringEditorRequest = false to null },
              onSaveRule = viewModel::saveRecurringRule,
              onDeleteRule = viewModel::deleteRecurringRule,
            )
          }

          if (billEditorRequest.first) {
            BillEditorSheet(
              editingBill = billEditorRequest.second,
              cards = uiState.cards,
              categories = uiState.categories,
              isLanternNight = uiState.payCycleConfig.darkModeEnabled,
              onDismiss = { billEditorRequest = false to null },
              onSaveBill = viewModel::saveBill,
              onDeleteBill = viewModel::deleteBill,
            )
          }

          payBillTarget?.let { targetBill ->
            PayBillSheet(
              bill = targetBill,
              cards = uiState.cards,
              onDismiss = { payBillTarget = null },
              onConfirmPay = { cardId, actualAmount, paidAt, note ->
                viewModel.payBill(
                  billId = targetBill.id,
                  cardId = cardId,
                  actualAmountCentavos = actualAmount,
                  paidAtMillis = paidAt,
                  note = note,
                )
              },
            )
          }

          billHistoryTarget?.let { historyBill ->
            BillHistoryDialog(
              bill = historyBill,
              transactions = uiState.transactions,
              cards = uiState.cards,
              onDismiss = { billHistoryTarget = null },
            )
          }

          if (showPaydaySettings) {
            PayCycleSettingsSheet(
              config = uiState.payCycleConfig,
              onDismiss = { showPaydaySettings = false },
              onSaveConfig = viewModel::updatePayCycleConfig,
              onToggleDarkMode = viewModel::toggleDarkMode,
              onToggleNotifications = { enabled ->
                viewModel.setNotificationsEnabled(enabled)
                if (enabled) requestNotificationPermission()
              },
              onOpenWelcomePage = viewModel::reopenWelcome,
              onOpenCategoryManager = { showCategoryManager = true },
              onClearLedgerRecords = viewModel::clearLedgerRecords,
              onResetAllData = viewModel::resetAllSanctuaryData,
            )
          }

          if (showCategoryManager) {
            CategoryManagerSheet(
              categories = uiState.categories,
              onDismiss = { showCategoryManager = false },
              onAddCategory = {
                categoryDialogRequest = Triple(CategoryType.EXPENSE, null, null)
                showCategoryDialog = true
              },
              onEditCategory = { cat ->
                categoryDialogRequest = Triple(cat.type, cat, null)
                showCategoryDialog = true
              },
              onDeleteCategory = viewModel::deleteCategory,
            )
          }

          if (showCategoryDialog) {
            val (type, editingCat, onCreatedCallback) = categoryDialogRequest
            CategoryEditorDialog(
              initialType = type,
              editingCategory = editingCat,
              onDismiss = { showCategoryDialog = false },
              onSave = { id, name, catType, iconKey, colorKey ->
                viewModel.saveCategory(
                  id = id,
                  name = name,
                  type = catType,
                  iconKey = iconKey,
                  pastelColorKey = colorKey,
                  onSaved = onCreatedCallback,
                )
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KomorebiBottomNavDock(
  currentRoute: String,
  urgentBillsCount: Int,
  isLanternNight: Boolean,
  onSelectTab: (TopTab) -> Unit,
) {
  Box(modifier = Modifier.fillMaxWidth()) {
    // Full-bleed surface bar covering navigation bars inset
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      shadowElevation = 6.dp,
      modifier = Modifier.matchParentSize(),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        HorizontalDivider(
          thickness = 1.dp,
          color =
            if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        )
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .height(68.dp)
          .padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TopTab.entries.forEach { tab ->
        val selected = currentRoute == tab.route
        if (tab.isCenterHome) {
          val scale by
            animateFloatAsState(
              targetValue = if (selected) 1.07f else 1.0f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
              label = "home_nav_scale",
            )
          val badgeBg =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.primaryContainer
          val badgeInk =
            if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onPrimaryContainer
          val badgeBorder =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

          Column(
            modifier =
              Modifier.weight(1.18f)
                .offset(y = (-8).dp)
                .minimumInteractiveComponentSize()
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  role = Role.Tab,
                  onClick = { onSelectTab(tab) },
                )
                .testTag("nav_tab_${tab.route}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = badgeBg,
              border = BorderStroke(if (selected) 2.dp else 1.4.dp, badgeBorder),
              shadowElevation = if (selected) 8.dp else 4.dp,
              modifier =
                Modifier.size(width = 56.dp, height = 46.dp)
                  .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                  }
                  .clip(RoundedCornerShape(18.dp))
                  .clickable(role = Role.Tab, onClick = { onSelectTab(tab) }),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = tab.selectedIcon,
                  contentDescription = tab.label,
                  tint = badgeInk,
                  modifier = Modifier.size(if (selected) 26.dp else 23.dp),
                )
              }
            }
            Spacer(Modifier.height(3.dp))
            Text(
              text = tab.label,
              fontSize = 11.sp,
              lineHeight = 12.sp,
              fontWeight = FontWeight.Bold,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          Column(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Tab, onClick = { onSelectTab(tab) })
                .padding(vertical = 6.dp)
                .testTag("nav_tab_${tab.route}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent
                  )
                  .padding(horizontal = 14.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint =
                  if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
              )
              if (tab == TopTab.BILLS && urgentBillsCount > 0) {
                Box(
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .offset(x = 5.dp, y = (-2).dp)
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.error)
                )
              }
            }
            Spacer(Modifier.height(2.dp))
            Text(
              text = tab.label,
              fontSize = 11.sp,
              lineHeight = 12.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color =
                if (selected) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

