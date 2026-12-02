package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BankCard
import com.example.data.model.Bill
import com.example.data.model.CardType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.IconKey
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.RecurringRule
import com.example.data.model.SavingsGoal

@Database(
  entities = [
    BankCard::class,
    Category::class,
    LedgerTransaction::class,
    SavingsGoal::class,
    RecurringRule::class,
    Bill::class,
  ],
  version = 2,
  exportSchema = false,
)
@TypeConverters(BudgetTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun bankCardDao(): BankCardDao
  abstract fun categoryDao(): CategoryDao
  abstract fun ledgerTransactionDao(): LedgerTransactionDao
  abstract fun savingsGoalDao(): SavingsGoalDao
  abstract fun recurringRuleDao(): RecurringRuleDao
  abstract fun billDao(): BillDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE ledger_transactions ADD COLUMN billId INTEGER")
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bills` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `title` TEXT NOT NULL,
              `kind` TEXT NOT NULL,
              `amountCentavos` INTEGER NOT NULL,
              `lastPaidAmountCentavos` INTEGER,
              `isVariableAmount` INTEGER NOT NULL,
              `frequency` TEXT NOT NULL,
              `dueDayPrimary` INTEGER NOT NULL,
              `dueDaySecondary` INTEGER,
              `isEndOfMonthSecondary` INTEGER NOT NULL,
              `nextDueDateMillis` INTEGER NOT NULL,
              `lastPaidDateMillis` INTEGER,
              `cardId` INTEGER,
              `categoryId` INTEGER,
              `remindDaysBefore` INTEGER NOT NULL,
              `totalInstallments` INTEGER,
              `paidInstallments` INTEGER NOT NULL,
              `iconKey` TEXT NOT NULL,
              `pastelColorKey` TEXT NOT NULL,
              `status` TEXT NOT NULL,
              `notes` TEXT NOT NULL,
              `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "komorebi_budget.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { instance = it }
        }
    }

    fun defaultEmployeeCategories(): List<Category> =
      listOf(
        // Expense Categories
        Category(name = "Commute & Grab", type = CategoryType.EXPENSE, iconKey = IconKey.COMMUTE.name, pastelColorKey = PastelColorKey.SKY_BREEZE.name, isDefault = true, sortOrder = 1),
        Category(name = "Lunch & Coffee", type = CategoryType.EXPENSE, iconKey = IconKey.COFFEE.name, pastelColorKey = PastelColorKey.PEACH_HONEY.name, isDefault = true, sortOrder = 2),
        Category(name = "Groceries", type = CategoryType.EXPENSE, iconKey = IconKey.GROCERIES.name, pastelColorKey = PastelColorKey.SAGE_MIST.name, isDefault = true, sortOrder = 3),
        Category(name = "Rent & Home", type = CategoryType.EXPENSE, iconKey = IconKey.HOME.name, pastelColorKey = PastelColorKey.CLAY_TERRACOTTA.name, isDefault = true, sortOrder = 4),
        Category(name = "Electricity & Water", type = CategoryType.EXPENSE, iconKey = IconKey.UTILITIES.name, pastelColorKey = PastelColorKey.BUTTERCREAM.name, isDefault = true, sortOrder = 5),
        Category(name = "Mobile & Fiber", type = CategoryType.EXPENSE, iconKey = IconKey.MOBILE.name, pastelColorKey = PastelColorKey.LAVENDER_DEW.name, isDefault = true, sortOrder = 6),
        Category(name = "Work & Gear", type = CategoryType.EXPENSE, iconKey = IconKey.WORK.name, pastelColorKey = PastelColorKey.SEAFOAM_MINT.name, isDefault = true, sortOrder = 7),
        Category(name = "Healthcare", type = CategoryType.EXPENSE, iconKey = IconKey.HEALTH.name, pastelColorKey = PastelColorKey.SAKURA_BLUSH.name, isDefault = true, sortOrder = 8),
        Category(name = "Dining & Treats", type = CategoryType.EXPENSE, iconKey = IconKey.DINING.name, pastelColorKey = PastelColorKey.PEACH_HONEY.name, isDefault = true, sortOrder = 9),
        Category(name = "Family Support", type = CategoryType.EXPENSE, iconKey = IconKey.FAMILY.name, pastelColorKey = PastelColorKey.SAKURA_BLUSH.name, isDefault = true, sortOrder = 10),
        Category(name = "Shopping", type = CategoryType.EXPENSE, iconKey = IconKey.SHOPPING.name, pastelColorKey = PastelColorKey.LAVENDER_DEW.name, isDefault = true, sortOrder = 11),
        Category(name = "Leisure & Films", type = CategoryType.EXPENSE, iconKey = IconKey.LEISURE.name, pastelColorKey = PastelColorKey.SKY_BREEZE.name, isDefault = true, sortOrder = 12),
        // Income Categories
        Category(name = "Paycheck Salary", type = CategoryType.INCOME, iconKey = IconKey.SALARY.name, pastelColorKey = PastelColorKey.SAGE_MIST.name, isDefault = true, sortOrder = 20),
        Category(name = "Bonus & 13th Month", type = CategoryType.INCOME, iconKey = IconKey.BONUS.name, pastelColorKey = PastelColorKey.BUTTERCREAM.name, isDefault = true, sortOrder = 21),
        Category(name = "Side Hustle", type = CategoryType.INCOME, iconKey = IconKey.FREELANCE.name, pastelColorKey = PastelColorKey.SEAFOAM_MINT.name, isDefault = true, sortOrder = 22),
        Category(name = "Card Top-Up / Refund", type = CategoryType.INCOME, iconKey = IconKey.WALLET.name, pastelColorKey = PastelColorKey.SKY_BREEZE.name, isDefault = true, sortOrder = 23),
      )

    fun defaultCashWallet(): BankCard =
      BankCard(
        name = "Cash on Hand",
        bankLabel = "Cash",
        cardType = CardType.CASH,
        lastFour = "",
        balanceCentavos = 0L,
        pastelColorKey = PastelColorKey.BUTTERCREAM.name,
      )
  }
}
