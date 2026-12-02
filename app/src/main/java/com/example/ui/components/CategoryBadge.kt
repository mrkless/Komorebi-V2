package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.Category
import com.example.data.model.LedgerTransaction
import com.example.data.model.PastelColorKey
import com.example.data.model.TransactionType
import com.example.data.model.toIconKey
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

@Composable
fun TransactionRowCard(
  transaction: LedgerTransaction,
  category: Category?,
  fromCard: BankCard?,
  toCard: BankCard?,
  goalName: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val isNight = MaterialTheme.colorScheme.background.luminance() < 0.5f

  val swatch =
    when (transaction.type) {
      TransactionType.TRANSFER -> PastelColorKey.SKY_BREEZE.swatch
      TransactionType.GOAL_CONTRIBUTION -> PastelColorKey.BUTTERCREAM.swatch
      else -> (category?.pastelColorKey?.toPastelColorKey() ?: PastelColorKey.SAGE_MIST).toSwatch()
    }

  val iconCircleBg =
    if (isNight) lerp(swatch.pillBg, Color(0xFF2B221A), 0.24f) else swatch.pillBg

  val icon =
    when (transaction.type) {
      TransactionType.TRANSFER -> Icons.Rounded.SwapHoriz
      TransactionType.GOAL_CONTRIBUTION -> Icons.Rounded.Savings
      else -> (category?.iconKey?.toIconKey())?.vector ?: Icons.Rounded.Savings
    }

  val title =
    when {
      transaction.note.isNotBlank() -> transaction.note
      transaction.type == TransactionType.TRANSFER ->
        "${fromCard?.bankLabel ?: "Card"} → ${toCard?.bankLabel ?: "Card"}"
      transaction.type == TransactionType.GOAL_CONTRIBUTION ->
        goalName ?: "Savings Goal"
      else -> category?.name ?: transaction.type.label
    }

  val subtitle =
    buildString {
      when (transaction.type) {
        TransactionType.TRANSFER ->
          append("${fromCard?.name ?: "Card"} → ${toCard?.name ?: "Card"}")
        TransactionType.GOAL_CONTRIBUTION -> {
          append(fromCard?.name ?: "Card")
          if (!goalName.isNullOrBlank()) append(" • $goalName")
        }
        else -> {
          append(category?.name ?: transaction.type.label)
          if (fromCard != null) append(" • ${fromCard.name}")
        }
      }
      append(" • ${timeFormat.format(Date(transaction.timestampMillis))}")
    }

  val amountColor =
    when (transaction.type) {
      TransactionType.INCOME -> MaterialTheme.colorScheme.primary
      TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
      TransactionType.TRANSFER -> MaterialTheme.colorScheme.secondary
      TransactionType.GOAL_CONTRIBUTION -> MaterialTheme.colorScheme.tertiary
    }

  val formattedAmount =
    when (transaction.type) {
      TransactionType.INCOME -> CurrencyFormatter.formatPeso(transaction.amountCentavos, includeSign = true)
      TransactionType.EXPENSE -> "-${CurrencyFormatter.formatPeso(transaction.amountCentavos)}"
      TransactionType.TRANSFER -> CurrencyFormatter.formatPeso(transaction.amountCentavos)
      TransactionType.GOAL_CONTRIBUTION -> CurrencyFormatter.formatPeso(transaction.amountCentavos)
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        }
        .testTag("transaction_row_${transaction.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(44.dp).clip(CircleShape).background(iconCircleBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = category?.name ?: transaction.type.label,
          tint = swatch.pillInk,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (transaction.isPaycheck && transaction.type == TransactionType.INCOME) {
            val salaryBg = if (isNight) Color(0xFF3A2D18) else Color(0xFFFBF0CC)
            val salaryInk = if (isNight) Color(0xFFF6C46A) else Color(0xFF7A5612)
            Surface(
              shape = RoundedCornerShape(50),
              color = salaryBg,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Eco,
                  contentDescription = "Salary paycheck",
                  tint = salaryInk,
                  modifier = Modifier.size(11.dp),
                )
                Text(
                  text = "Salary",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = salaryInk,
                )
              }
            }
          }
          if (transaction.recurringRuleId != null) {
            Icon(
              imageVector = Icons.Rounded.Repeat,
              contentDescription = "Recurring",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Text(
        text = formattedAmount,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = amountColor,
      )
    }
  }
}
