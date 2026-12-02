package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.ButtercreamSwatch
import com.example.ui.theme.ClayTerracottaSwatch
import com.example.ui.theme.LavenderDewSwatch
import com.example.ui.theme.PastelSwatchColors
import com.example.ui.theme.PeachHoneySwatch
import com.example.ui.theme.SageMistSwatch
import com.example.ui.theme.SakuraBlushSwatch
import com.example.ui.theme.SeafoamMintSwatch
import com.example.ui.theme.SkyBreezeSwatch

enum class CardType(val label: String) {
  CASH("Cash"),
  PAYROLL("Payroll"),
  DEBIT("Debit Card"),
  SAVINGS("Savings"),
  EWALLET("E-Wallet"),
  CREDIT("Credit Card"),
}

enum class TransactionType(val label: String) {
  INCOME("Deposit"),
  EXPENSE("Expense"),
  TRANSFER("Transfer"),
  GOAL_CONTRIBUTION("Goal Save"),
}

enum class CategoryType(val label: String) {
  EXPENSE("Expense"),
  INCOME("Income"),
}

enum class RecurringFrequency(val label: String) {
  DAILY("Daily"),
  WEEKLY("Weekly"),
  SEMI_MONTHLY("Semi-Monthly"),
  MONTHLY("Monthly"),
  YEARLY("Yearly"),
}

enum class BillKind(val label: String, val shortLabel: String) {
  COMMON("Common Bill", "Common"),
  UTILITY("Utility Bill", "Utility"),
  SUBSCRIPTION("Subscription", "Sub"),
  INSTALLMENT("Installment", "Installment"),
}

enum class BillFrequency(val label: String) {
  ONE_TIME("One-Time"),
  WEEKLY("Weekly"),
  SEMI_MONTHLY("Semi-Monthly"),
  MONTHLY("Monthly"),
  YEARLY("Yearly"),
}

enum class BillStatus(val label: String) {
  UPCOMING("Upcoming"),
  COMPLETED("Completed"),
  PAUSED("Paused"),
}

enum class PayCycleType(val label: String) {
  WEEKLY("Weekly"),
  BI_WEEKLY("Bi-Weekly"),
  SEMI_MONTHLY("Semi-Monthly"),
  MONTHLY("Monthly"),
}

enum class AnalyticsPeriod(val label: String) {
  CURRENT_PAY_CYCLE("This Pay Cycle"),
  THIS_MONTH("This Month"),
  LAST_3_MONTHS("Last 3 Months"),
  ALL_TIME("All Time"),
}

enum class PastelColorKey(val label: String, val swatch: PastelSwatchColors) {
  SAGE_MIST("Meadow Sage", SageMistSwatch),
  SKY_BREEZE("Morning Sky", SkyBreezeSwatch),
  BUTTERCREAM("Sunlit Butter", ButtercreamSwatch),
  SAKURA_BLUSH("Sakura Blush", SakuraBlushSwatch),
  LAVENDER_DEW("Lavender Mist", LavenderDewSwatch),
  PEACH_HONEY("Peach Honey", PeachHoneySwatch),
  SEAFOAM_MINT("Seafoam Mint", SeafoamMintSwatch),
  CLAY_TERRACOTTA("Warm Clay", ClayTerracottaSwatch),
}

enum class IconKey(val label: String, val vector: ImageVector) {
  COMMUTE("Commute", Icons.Rounded.DirectionsBus),
  COFFEE("Coffee & Lunch", Icons.Rounded.Coffee),
  DINING("Dining", Icons.Rounded.Restaurant),
  GROCERIES("Groceries", Icons.Rounded.ShoppingCart),
  HOME("Rent & Home", Icons.Rounded.Home),
  UTILITIES("Utilities", Icons.Rounded.Bolt),
  MOBILE("Mobile & Fiber", Icons.Rounded.PhoneAndroid),
  WORK("Work & Office", Icons.Rounded.Work),
  LAPTOP("Tech & Gear", Icons.Rounded.LaptopMac),
  HEALTH("Health", Icons.Rounded.LocalHospital),
  SHOPPING("Shopping", Icons.Rounded.ShoppingBag),
  FAMILY("Family", Icons.Rounded.Favorite),
  LEISURE("Leisure", Icons.Rounded.Movie),
  TRAVEL("Travel", Icons.Rounded.Flight),
  EDUCATION("Learning", Icons.Rounded.School),
  PETS("Pets", Icons.Rounded.Pets),
  SELF_CARE("Self Care", Icons.Rounded.Spa),
  SALARY("Salary", Icons.Rounded.Payments),
  BONUS("Bonus", Icons.Rounded.CardGiftcard),
  FREELANCE("Side Hustle", Icons.Rounded.Paid),
  SAVINGS("Savings", Icons.Rounded.Savings),
  BANK("Bank", Icons.Rounded.AccountBalance),
  CARD("Card", Icons.Rounded.CreditCard),
  WALLET("Wallet", Icons.Rounded.AccountBalanceWallet),
  EWALLET("E-Wallet", Icons.Rounded.Smartphone),
  SPARKLE("Dream", Icons.Rounded.AutoAwesome),
  RECEIPT("Bills", Icons.Rounded.ReceiptLong),
  SUBSCRIPTION("Subscriptions", Icons.Rounded.Autorenew),
  WATER("Water Bill", Icons.Rounded.WaterDrop),
}

fun PastelColorKey.toSwatch(): PastelSwatchColors = swatch

fun String.toPastelColorKey(): PastelColorKey =
  PastelColorKey.entries.firstOrNull { it.name == this } ?: PastelColorKey.SAGE_MIST

fun String.toIconKey(): IconKey =
  IconKey.entries.firstOrNull { it.name == this } ?: IconKey.SPARKLE
