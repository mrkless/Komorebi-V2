package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BankCard
import com.example.domain.CurrencyFormatter
import com.example.ui.BudgetUiState
import com.example.ui.components.AnimatedPesoText
import com.example.ui.components.BreathingContainer
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.PastelBankCardItem
import com.example.ui.components.SectionHeading
import com.example.ui.components.StaggeredEntrance

@Composable
fun CardsWalletScreen(
  uiState: BudgetUiState,
  onAddCard: () -> Unit,
  onEditCard: (BankCard) -> Unit,
  onDepositToCard: (BankCard) -> Unit,
  onTransferFromCard: (BankCard) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isLanternNight = uiState.payCycleConfig.darkModeEnabled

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
            title = "Cash & Bank Cards",
            subtitle = "${uiState.cards.size} active wallet(s)",
          )
          Button(
            onClick = onAddCard,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.testTag("add_bank_card_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Wallet")
          }
        }
      }

      // Cozy Illustrated Ghibli Summary Card (restored with crisp contrast & floating leaves/fireflies)
      item {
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
                  painter = painterResource(id = R.drawable.img_empty_wallet),
                  contentDescription = "Cozy leather cardholder and teacup on sunlit wooden desk",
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
              Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Total Cash & Card Balance",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AnimatedPesoText(
                  targetCentavos = uiState.totalLiquidBalanceCentavos,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f),
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(
                        text = "Cash",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                      )
                      Text(
                        text = CurrencyFormatter.formatPeso(uiState.cashBalanceCentavos),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                      )
                    }
                  }
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f),
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(
                        text = "Bank & E-Wallets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                      )
                      Text(
                        text = CurrencyFormatter.formatPeso(uiState.bankCardsBalanceCentavos),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (uiState.cards.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_empty_wallet),
                contentDescription = "Cozy leather cardholder and teacup on wooden desk",
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(18.dp)),
              )
              Text(
                text = "Add Cash, Bank Card, or E-Wallet",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "BDO, BPI, Maya, MariBank, GoTyme, GCash, or any custom wallet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = onAddCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("empty_state_add_card_button"),
              ) {
                Text("Add Wallet")
              }
            }
          }
        }
      } else {
        itemsIndexed(items = uiState.cards, key = { _, card -> card.id }) { idx, card ->
          StaggeredEntrance(index = idx) {
            PastelBankCardItem(
              card = card,
              onCardClick = { onEditCard(card) },
              onDepositClick = { onDepositToCard(card) },
              onTransferClick = { onTransferFromCard(card) },
            )
          }
        }
      }
    }
  }
}
