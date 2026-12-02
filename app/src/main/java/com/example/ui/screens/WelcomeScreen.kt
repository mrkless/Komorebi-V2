package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PayCycleConfig
import com.example.ui.components.BreathingContainer
import com.example.ui.components.GhibliSpiritMascot
import com.example.ui.components.LanternLampGlowBackdrop
import com.example.ui.components.MeadowFloatingMotes
import com.example.ui.components.SwingingLanternToggle
import kotlinx.coroutines.launch

private data class StoryChapter(
  val chapterLabel: String,
  val title: String,
  val storyText: String,
  val pokoWhisper: String,
  val imageRes: Int,
  val etymologyTag: String? = null,
  val etymologyMeaning: String? = null,
)

@Composable
fun WelcomeScreen(
  initialConfig: PayCycleConfig,
  onToggleDarkMode: (Boolean) -> Unit,
  onGetStarted: (PayCycleConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isLanternNight = initialConfig.darkModeEnabled
  val haptics = LocalHapticFeedback.current

  val chapters = remember(isLanternNight) {
    listOf(
      StoryChapter(
        chapterLabel = "Prologue • Sunlit Leaves",
        title = "The Whispering Meadow",
        storyText =
          "Beyond the cedar hills lies a quiet clearing where your pesos rest in calm order—far from hurried spreadsheets and heavy noise.",
        pokoWhisper = "Welcome, traveler! Let's keep your coins as calm as the breeze.",
        imageRes = R.drawable.img_meadow_banner,
        etymologyTag = "木漏れ日  ·  Komorebi (ko-mo-re-bi)",
        etymologyMeaning =
          "The gentle sunlight that filters through swaying tree leaves—a quiet reminder to let everyday finances breathe in peace.",
      ),
      StoryChapter(
        chapterLabel = "Chapter I • The Tea Table",
        title = "A Pouch, A Cup of Tea",
        storyText =
          "Here on the sunlit table, every peso in your pocket, bank card, or e-wallet rests in harmony. Log salary pay or small coffees in a single breath.",
        pokoWhisper = "Cash and digital wallets live peacefully side by side.",
        imageRes = R.drawable.img_empty_wallet,
      ),
      StoryChapter(
        chapterLabel = "Chapter II • The Ledger Desk",
        title = "Bills Kept in Quiet Order",
        storyText =
          "Neatly tied envelopes, utility readings, subscriptions, and monthly installments gather gently in one ledger—reminding you softly before each due date.",
        pokoWhisper = "No bill ever catches a calm cottage by surprise.",
        imageRes = R.drawable.img_bills_ledger,
      ),
      StoryChapter(
        chapterLabel = "Chapter III • The Glass Jar",
        title = "Sprouts of Tomorrow",
        storyText =
          "Drop by drop, modest savings gather like morning dew inside a glass jar—growing quietly into green sprouts for the journeys you dream of.",
        pokoWhisper = "Even tiny seeds grow sturdy roots with patience.",
        imageRes = R.drawable.img_savings_sprout,
      ),
      StoryChapter(
        chapterLabel =
          if (isLanternNight) "Chapter IV • Dusk & Lanternlight"
          else "Chapter IV • Sunlit Porch",
        title =
          if (isLanternNight) "The Warm Cottage Lantern"
          else "The Sunlit Meadow Cottage",
        storyText =
          if (isLanternNight) {
            "When evening settles and fireflies rise above the clover, hang a warm paper lantern by your porch. Your peaceful sanctuary is ready whenever you are."
          } else {
            "Morning sunlight warms the cottage porch while birdsong drifts across the meadow. Switch freely between Meadow Day and Lantern Night anytime."
          },
        pokoWhisper = "Choose Meadow Day or Lantern Night below to set your mood.",
        imageRes = if (isLanternNight) R.drawable.img_lantern_banner else R.drawable.img_meadow_banner,
      ),
    )
  }

  val pagerState = rememberPagerState(pageCount = { chapters.size })
  val coroutineScope = rememberCoroutineScope()
  val isLastPage = pagerState.currentPage == chapters.lastIndex

  val visualNight = isLanternNight

  val backdrop =
    if (visualNight) {
      Brush.verticalGradient(listOf(Color(0xFF0E1018), Color(0xFF171513), Color(0xFF231B14)))
    } else {
      Brush.verticalGradient(listOf(Color(0xFFE0EFF5), Color(0xFFFBF7EE), Color(0xFFECF4E6)))
    }

  Box(
    modifier = modifier.fillMaxSize().background(backdrop).statusBarsPadding().navigationBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    LanternLampGlowBackdrop(isLanternNight = visualNight)
    MeadowFloatingMotes(isLanternNight = visualNight, modifier = Modifier.fillMaxSize())

    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
      // Top Storybook Ribbon
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Komorebi Storybook",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color =
              if (visualNight && !isLanternNight) Color(0xFFFBF3E4)
              else MaterialTheme.colorScheme.onBackground,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SwingingLanternToggle(
            isLanternNight = isLanternNight,
            onToggle = { onToggleDarkMode(!isLanternNight) },
            testTag = "welcome_theme_toggle",
          )
          if (!isLastPage) {
            TextButton(
              onClick = {
                onGetStarted(initialConfig.copy(onboardingDismissed = true))
              },
              modifier = Modifier.testTag("welcome_skip_button"),
            ) {
              Text(
                text = "Skip",
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      // Illustrated Pager Storybook Card
      BreathingContainer {
        HorizontalPager(
          state = pagerState,
          modifier = Modifier.fillMaxWidth(),
        ) { pageIdx ->
          val chapter = chapters[pageIdx]
          val cardNight = isLanternNight
          val pageImage =
            if (pageIdx == 0 && isLanternNight) R.drawable.img_lantern_banner else chapter.imageRes
          val cardBg = MaterialTheme.colorScheme.surface
          val cardInk = MaterialTheme.colorScheme.onSurface
          val cardSubInk = MaterialTheme.colorScheme.onSurfaceVariant
          val cardAccent = MaterialTheme.colorScheme.primary

          Surface(
            shape = RoundedCornerShape(28.dp),
            color = cardBg,
            border =
              BorderStroke(
                width = 1.2.dp,
                color =
                  if (cardNight) Color(0xFFF5BA62).copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
            shadowElevation = if (cardNight) 8.dp else 4.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          ) {
            Column {
              Box(modifier = Modifier.fillMaxWidth().height(216.dp)) {
                Crossfade(
                  targetState = pageImage,
                  animationSpec = tween(420),
                  label = "story_image_crossfade",
                ) { resId ->
                  Image(
                    painter = painterResource(id = resId),
                    contentDescription = chapter.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(54.dp)
                      .align(Alignment.BottomCenter)
                      .background(Brush.verticalGradient(listOf(Color.Transparent, cardBg)))
                )
                MeadowFloatingMotes(
                  isLanternNight = cardNight,
                  modifier = Modifier.fillMaxSize(),
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = cardBg.copy(alpha = 0.90f),
                  border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.45f)),
                  modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                ) {
                  Text(
                    text = chapter.chapterLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = cardAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = chapter.title,
                  style = MaterialTheme.typography.headlineSmall,
                  color = cardInk,
                )
                if (chapter.etymologyTag != null && chapter.etymologyMeaning != null) {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardAccent.copy(alpha = if (cardNight) 0.10f else 0.08f),
                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth().testTag("welcome_komorebi_meaning"),
                  ) {
                    Column(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.WbSunny,
                          contentDescription = null,
                          tint = cardAccent,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = chapter.etymologyTag,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          color = cardAccent,
                        )
                      }
                      Text(
                        text = chapter.etymologyMeaning,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = cardInk.copy(alpha = 0.90f),
                      )
                    }
                  }
                }
                Text(
                  text = chapter.storyText,
                  style = MaterialTheme.typography.bodyMedium,
                  color = cardSubInk,
                )

                // Poko's story guide whisper
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = cardAccent.copy(alpha = 0.12f),
                  border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.25f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    GhibliSpiritMascot(
                      isLanternNight = cardNight,
                      modifier = Modifier.size(36.dp),
                    )
                    Text(
                      text = "“${chapter.pokoWhisper}”",
                      style = MaterialTheme.typography.bodySmall,
                      fontStyle = FontStyle.Italic,
                      color = cardInk,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Chapter Dots
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        chapters.indices.forEach { idx ->
          val active = idx == pagerState.currentPage
          Box(
            modifier =
              Modifier.padding(horizontal = 4.dp)
                .height(8.dp)
                .width(if (active) 24.dp else 8.dp)
                .clip(CircleShape)
                .background(
                  if (active) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
                .clickable { coroutineScope.launch { pagerState.animateScrollToPage(idx) } }
          )
        }
      }

      // Day / Lantern Mode Switcher on Final Chapter + Navigation Controls
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AnimatedContent(
          targetState = isLastPage,
          transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
          label = "welcome_footer_anim",
        ) { last ->
          if (last) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                val daySelected = !isLanternNight
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (daySelected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                  border =
                    if (daySelected) {
                      BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    } else null,
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (isLanternNight) onToggleDarkMode(false)
                      }
                      .testTag("welcome_day_mode_button"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.WbSunny,
                      contentDescription = null,
                      tint =
                        if (daySelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Meadow Day",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (daySelected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (daySelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                val nightSelected = isLanternNight
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (nightSelected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                  border =
                    if (nightSelected) {
                      BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    } else null,
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isLanternNight) onToggleDarkMode(true)
                      }
                      .testTag("welcome_lantern_mode_button"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.NightsStay,
                      contentDescription = null,
                      tint =
                        if (nightSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Lantern Night",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (nightSelected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (nightSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          } else {
            Spacer(Modifier.height(2.dp))
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (pagerState.currentPage > 0) {
            OutlinedButton(
              onClick = {
                coroutineScope.launch {
                  pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
              },
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.height(54.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous chapter")
            }
          }

          Button(
            onClick = {
              if (isLastPage) {
                onGetStarted(initialConfig.copy(onboardingDismissed = true))
              } else {
                coroutineScope.launch {
                  pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
              }
            },
            shape = RoundedCornerShape(20.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier.weight(1f).height(54.dp).testTag("welcome_get_started_button"),
          ) {
            Text(
              text =
                when {
                  !isLastPage -> "Turn the Page"
                  isLanternNight -> "Light the Lantern"
                  else -> "Enter the Meadow"
                },
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
          }
        }
      }

      // Poetic Creator Signature (visible on Prologue / 1st page only)
      AnimatedVisibility(
        visible = pagerState.currentPage == 0,
        enter = fadeIn(tween(240)) + expandVertically(),
        exit = fadeOut(tween(180)) + shrinkVertically(),
        modifier = Modifier.align(Alignment.CenterHorizontally),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          border =
            BorderStroke(
              width = 1.dp,
              color =
                (if (visualNight) Color(0xFFF5BA62) else MaterialTheme.colorScheme.outlineVariant)
                  .copy(alpha = 0.32f),
            ),
          modifier = Modifier.testTag("welcome_creator_signature"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Spa,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append("Crafted under sunlit leaves by ")
                  }
                  withStyle(
                    SpanStyle(
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  ) {
                    append("Lester Bucag")
                  }
                },
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
