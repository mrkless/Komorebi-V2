package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_cards")
data class BankCard(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val bankLabel: String,
  val cardType: CardType,
  val lastFour: String = "",
  val balanceCentavos: Long = 0L,
  val pastelColorKey: String = PastelColorKey.SAGE_MIST.name,
  val isArchived: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class Category(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val type: CategoryType,
  val iconKey: String = IconKey.SPARKLE.name,
  val pastelColorKey: String = PastelColorKey.SAGE_MIST.name,
  val isDefault: Boolean = false,
  val sortOrder: Int = 0,
)

@Entity(tableName = "ledger_transactions")
data class LedgerTransaction(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: TransactionType,
  val amountCentavos: Long,
  val cardId: Long,
  val toCardId: Long? = null,
  val categoryId: Long? = null,
  val goalId: Long? = null,
  val note: String = "",
  val timestampMillis: Long = System.currentTimeMillis(),
  val recurringRuleId: Long? = null,
  val billId: Long? = null,
  val isPaycheck: Boolean = false,
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val targetAmountCentavos: Long,
  val monthlyTargetCentavos: Long = 0L,
  val currentSavedCentavos: Long = 0L,
  val linkedCardId: Long? = null,
  val iconKey: String = IconKey.SAVINGS.name,
  val pastelColorKey: String = PastelColorKey.BUTTERCREAM.name,
  val targetDateMillis: Long? = null,
  val isCompleted: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recurring_rules")
data class RecurringRule(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val type: TransactionType,
  val amountCentavos: Long,
  val cardId: Long,
  val categoryId: Long?,
  val frequency: RecurringFrequency,
  val dayOfMonthPrimary: Int = 15,
  val dayOfMonthSecondary: Int? = 30,
  val isEndOfMonthSecondary: Boolean = true,
  val nextDueDateMillis: Long,
  val autoPost: Boolean = false,
  val isActive: Boolean = true,
)

@Entity(tableName = "bills")
data class Bill(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val kind: BillKind = BillKind.COMMON,
  val amountCentavos: Long,
  val lastPaidAmountCentavos: Long? = null,
  val isVariableAmount: Boolean = false,
  val frequency: BillFrequency = BillFrequency.MONTHLY,
  val dueDayPrimary: Int = 15,
  val dueDaySecondary: Int? = null,
  val isEndOfMonthSecondary: Boolean = false,
  val nextDueDateMillis: Long,
  val lastPaidDateMillis: Long? = null,
  val cardId: Long? = null,
  val categoryId: Long? = null,
  val remindDaysBefore: Int = 3,
  val totalInstallments: Int? = null,
  val paidInstallments: Int = 0,
  val iconKey: String = IconKey.RECEIPT.name,
  val pastelColorKey: String = PastelColorKey.BUTTERCREAM.name,
  val status: BillStatus = BillStatus.UPCOMING,
  val notes: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
)
