package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BankCard
import com.example.data.model.CardType
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch

@Composable
fun PastelBankCardItem(
  card: BankCard,
  onCardClick: () -> Unit,
  onDepositClick: () -> Unit,
  onTransferClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val swatch = card.pastelColorKey.toPastelColorKey().toSwatch()
  val isNight = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.98f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "card_press",
    )

  val cardStart =
    if (isNight) lerp(swatch.gradientStart, Color(0xFF2B221A), 0.16f) else swatch.gradientStart
  val cardEnd =
    if (isNight) lerp(swatch.gradientEnd, Color(0xFF211A14), 0.20f) else swatch.gradientEnd
  val badgeContainer =
    if (isNight) Color(0xFF282017).copy(alpha = 0.86f) else Color(0xEBFFFDF8)
  val badgeContent =
    if (isNight) Color(0xFFF6EAD4) else swatch.pillInk
  val actionContainer =
    if (isNight) Color(0xFF282017).copy(alpha = 0.88f) else Color(0xF5FFFDF8)
  val actionContent =
    if (isNight) Color(0xFFF6EAD4) else swatch.pillInk

  val accountIcon =
    when (card.cardType) {
      CardType.CASH -> Icons.Rounded.AccountBalanceWallet
      CardType.EWALLET -> Icons.Rounded.Smartphone
      else -> Icons.Rounded.AccountBalance
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(24.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCardClick()
          },
        )
        .testTag("bank_card_${card.id}"),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = if (isNight) 5.dp else 2.dp,
    tonalElevation = 1.dp,
    color = Color.Transparent,
  ) {
    Box(
      modifier =
        Modifier.background(
            brush = Brush.linearGradient(listOf(cardStart, cardEnd))
          )
          .padding(18.dp)
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawCircle(
          color =
            if (isNight) Color(0xFFFFD88A).copy(alpha = 0.14f)
            else Color.White.copy(alpha = 0.28f),
          radius = size.height * 0.55f,
          center = Offset(size.width * 0.92f, size.height * 0.15f),
        )
        val leafPath =
          Path().apply {
            moveTo(size.width * 0.72f, size.height * 0.85f)
            quadraticTo(
              size.width * 0.85f,
              size.height * 0.50f,
              size.width * 0.98f,
              size.height * 0.62f,
            )
            quadraticTo(
              size.width * 0.88f,
              size.height * 0.92f,
              size.width * 0.72f,
              size.height * 0.85f,
            )
          }
        drawPath(leafPath, color = swatch.pillInk.copy(alpha = 0.08f))
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(CircleShape)
                  .background(badgeContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = accountIcon,
                contentDescription = null,
                tint = badgeContent,
                modifier = Modifier.size(22.dp),
              )
            }
            Column {
              Text(
                text = card.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = swatch.pillInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val subtitleText =
                if (card.cardType == CardType.CASH) "Physical Cash"
                else {
                  val digits = if (card.lastFour.isNotBlank()) " •••• ${card.lastFour}" else ""
                  "${card.bankLabel}$digits"
                }
              Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = swatch.pillInk.copy(alpha = 0.88f),
                maxLines = 1,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = badgeContainer,
          ) {
            Text(
              text = card.cardType.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = badgeContent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = "Balance",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = swatch.pillInk.copy(alpha = 0.84f),
            )
            AnimatedPesoText(
              targetCentavos = card.balanceCentavos,
              style = MaterialTheme.typography.headlineMedium,
              color = swatch.pillInk,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTransferClick()
              },
              colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                  containerColor = actionContainer,
                  contentColor = actionContent,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("card_transfer_${card.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Move funds from ${card.name}",
              )
            }
            FilledTonalButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDepositClick()
              },
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor = actionContainer,
                  contentColor = actionContent,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("card_deposit_${card.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Add",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}
