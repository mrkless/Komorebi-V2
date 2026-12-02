package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.TypeConverter
import androidx.room.Update
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.BillFrequency
import com.example.data.model.BillKind
import com.example.data.model.BillStatus
import com.example.data.model.CardType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LedgerTransaction
import com.example.data.model.RecurringFrequency
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import kotlinx.coroutines.flow.Flow

class BudgetTypeConverters {
  @TypeConverter fun fromCardType(value: CardType): String = value.name
  @TypeConverter fun toCardType(value: String): CardType = CardType.valueOf(value)

  @TypeConverter fun fromTransactionType(value: TransactionType): String = value.name
  @TypeConverter fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

  @TypeConverter fun fromCategoryType(value: CategoryType): String = value.name
  @TypeConverter fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

  @TypeConverter fun fromRecurringFreq(value: RecurringFrequency): String = value.name
  @TypeConverter fun toRecurringFreq(value: String): RecurringFrequency = RecurringFrequency.valueOf(value)

  @TypeConverter fun fromBillKind(value: BillKind): String = value.name
  @TypeConverter fun toBillKind(value: String): BillKind = BillKind.valueOf(value)

  @TypeConverter fun fromBillFrequency(value: BillFrequency): String = value.name
  @TypeConverter fun toBillFrequency(value: String): BillFrequency = BillFrequency.valueOf(value)

  @TypeConverter fun fromBillStatus(value: BillStatus): String = value.name
  @TypeConverter fun toBillStatus(value: String): BillStatus = BillStatus.valueOf(value)
}

@Dao
interface BankCardDao {
  @Query("SELECT * FROM bank_cards WHERE isArchived = 0 ORDER BY createdAtMillis ASC")
  fun observeActiveCards(): Flow<List<BankCard>>

  @Query("SELECT * FROM bank_cards ORDER BY createdAtMillis ASC")
  fun observeAllCards(): Flow<List<BankCard>>

  @Query("SELECT * FROM bank_cards WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): BankCard?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(card: BankCard): Long

  @Update
  suspend fun update(card: BankCard)

  @Query("UPDATE bank_cards SET balanceCentavos = balanceCentavos + :deltaCentavos WHERE id = :cardId")
  suspend fun adjustBalance(cardId: Long, deltaCentavos: Long)

  @Query("UPDATE bank_cards SET balanceCentavos = 0")
  suspend fun resetAllBalances()

  @Query("DELETE FROM bank_cards WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM bank_cards")
  suspend fun deleteAll()
}

@Dao
interface CategoryDao {
  @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
  fun observeAllCategories(): Flow<List<Category>>

  @Query("SELECT COUNT(*) FROM categories")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(categories: List<Category>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(category: Category): Long

  @Update
  suspend fun update(category: Category)

  @Query("DELETE FROM categories WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM categories")
  suspend fun deleteAll()
}

@Dao
interface LedgerTransactionDao {
  @Query("SELECT * FROM ledger_transactions ORDER BY timestampMillis DESC, id DESC")
  fun observeAllTransactions(): Flow<List<LedgerTransaction>>

  @Query("SELECT * FROM ledger_transactions WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): LedgerTransaction?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transaction: LedgerTransaction): Long

  @Update
  suspend fun update(transaction: LedgerTransaction)

  @Query("DELETE FROM ledger_transactions WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM ledger_transactions")
  suspend fun deleteAll()
}

@Dao
interface SavingsGoalDao {
  @Query("SELECT * FROM savings_goals ORDER BY isCompleted ASC, createdAtMillis DESC")
  fun observeAllGoals(): Flow<List<SavingsGoal>>

  @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): SavingsGoal?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(goal: SavingsGoal): Long

  @Update
  suspend fun update(goal: SavingsGoal)

  @Query("UPDATE savings_goals SET currentSavedCentavos = 0, isCompleted = 0")
  suspend fun resetAllProgress()

  @Query("DELETE FROM savings_goals WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM savings_goals")
  suspend fun deleteAll()
}

@Dao
interface RecurringRuleDao {
  @Query("SELECT * FROM recurring_rules ORDER BY isActive DESC, nextDueDateMillis ASC")
  fun observeAllRules(): Flow<List<RecurringRule>>

  @Query("SELECT * FROM recurring_rules WHERE isActive = 1 AND nextDueDateMillis <= :upToMillis ORDER BY nextDueDateMillis ASC")
  suspend fun getDueActiveRules(upToMillis: Long): List<RecurringRule>

  @Query("SELECT * FROM recurring_rules WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): RecurringRule?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(rule: RecurringRule): Long

  @Update
  suspend fun update(rule: RecurringRule)

  @Query("DELETE FROM recurring_rules WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM recurring_rules")
  suspend fun deleteAll()
}

@Dao
interface BillDao {
  @Query("SELECT * FROM bills ORDER BY CASE status WHEN 'UPCOMING' THEN 0 WHEN 'PAUSED' THEN 1 ELSE 2 END, nextDueDateMillis ASC")
  fun observeAllBills(): Flow<List<Bill>>

  @Query("SELECT * FROM bills WHERE status = 'UPCOMING' ORDER BY nextDueDateMillis ASC")
  suspend fun getUpcomingBills(): List<Bill>

  @Query("SELECT * FROM bills WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): Bill?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(bill: Bill): Long

  @Update
  suspend fun update(bill: Bill)

  @Query("DELETE FROM bills WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM bills")
  suspend fun deleteAll()
}
