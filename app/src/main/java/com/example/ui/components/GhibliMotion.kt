package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.CurrencyFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun MeadowFloatingMotes(
  modifier: Modifier = Modifier,
  isLanternNight: Boolean = false,
  moteColor: Color = Color(0xFF4F935E),
  leafColor: Color = Color(0xFF7BB77E),
) {
  val infiniteTransition = rememberInfiniteTransition(label = "meadow_motes")
  val phase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2 * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = if (isLanternNight) 10000 else 14000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "mote_phase",
    )

  Canvas(modifier = modifier) {
    val particles =
      listOf(
        Triple(0.10f, 0.18f, 1.0f),
        Triple(0.28f, 0.56f, 0.85f),
        Triple(0.48f, 0.24f, 1.1f),
        Triple(0.70f, 0.42f, 0.95f),
        Triple(0.88f, 0.68f, 1.05f),
        Triple(0.18f, 0.80f, 0.80f),
        Triple(0.62f, 0.78f, 0.90f),
        Triple(0.84f, 0.18f, 0.92f),
      )

    if (isLanternNight) {
      // Warm pulsing golden fireflies with soft amber halos
      particles.forEachIndexed { idx, (fx, fy, scale) ->
        val angle = phase + idx * 0.85f
        val dx = cos(angle * 0.9f) * 12.dp.toPx()
        val dy = sin(angle * 1.15f) * 9.dp.toPx() - (sin(angle * 0.5f) * 5.dp.toPx())
        val center = Offset(size.width * fx + dx, size.height * fy + dy)
        val pulse = ((sin(angle * 1.8f) + 1f) * 0.5f).coerceIn(0.15f, 1f)
        val coreR = (3.8f * scale).dp.toPx() * (0.75f + 0.35f * pulse)
        val haloR = coreR * 3.4f

        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0xFFFFD67A).copy(alpha = 0.52f * pulse),
                  Color(0xFFF5A742).copy(alpha = 0.16f * pulse),
                  Color.Transparent,
                ),
              center = center,
              radius = haloR,
            ),
          radius = haloR,
          center = center,
        )
        drawCircle(
          color = Color(0xFFFFF4C8).copy(alpha = 0.55f + 0.45f * pulse),
          radius = coreR * 0.7f,
          center = center,
        )
      }
    } else {
      // Breezy floating Ghibli leaves and soft blossom petals across the meadow
      particles.forEachIndexed { idx, (fx, fy, scale) ->
        val angle = phase + idx * 0.92f
        val driftProgress = ((phase / (2f * PI.toFloat())) + idx * 0.13f) % 1f
        val baseX = (size.width * fx + cos(angle * 1.1f) * 16.dp.toPx())
        val baseY = ((size.height * (fy + driftProgress * 0.35f)) % size.height)
        val leafLen = (11.5f * scale).dp.toPx()
        val leafWidth = (5.4f * scale).dp.toPx()
        val tilt = angle * (180f / PI.toFloat()) * 0.35f + (idx * 28f)
        val alpha = (0.48f + 0.25f * sin(angle)).coerceIn(0.35f, 0.78f)
        val fillColor =
          when (idx % 3) {
            0 -> moteColor.copy(alpha = alpha)
            1 -> leafColor.copy(alpha = alpha)
            else -> Color(0xFFE3949F).copy(alpha = alpha * 0.9f) // tiny cherry blossom petal
          }

        val rad = tilt * (PI / 180.0)
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        fun rot(lx: Float, ly: Float): Offset =
          Offset(baseX + lx * cosA - ly * sinA, baseY + lx * sinA + ly * cosA)

        val pStart = rot(-leafLen * 0.5f, 0f)
        val pTop = rot(0f, -leafWidth)
        val pEnd = rot(leafLen * 0.5f, 0f)
        val pBottom = rot(0f, leafWidth)

        val leafPath =
          Path().apply {
            moveTo(pStart.x, pStart.y)
            quadraticTo(pTop.x, pTop.y, pEnd.x, pEnd.y)
            quadraticTo(pBottom.x, pBottom.y, pStart.x, pStart.y)
            close()
          }
        drawPath(leafPath, color = fillColor)

        if (idx % 3 != 2) {
          // Delicate leaf vein
          drawLine(
            color = Color(0xFFFFFDF6).copy(alpha = alpha * 0.65f),
            start = pStart,
            end = pEnd,
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }
}

@Composable
fun LanternLampGlowBackdrop(
  isLanternNight: Boolean,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "lamp_glow")
  val flicker by
    transition.animateFloat(
      initialValue = 0.88f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "lamp_flicker",
    )

  Canvas(modifier = modifier.fillMaxSize()) {
    if (isLanternNight) {
      val lampOrigin = Offset(size.width * 0.82f, size.height * 0.12f)
      val glowRadius = size.maxDimension * 0.65f * flicker
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFFF6B756).copy(alpha = 0.24f),
                Color(0xFFD98736).copy(alpha = 0.10f),
                Color.Transparent,
              ),
            center = lampOrigin,
            radius = glowRadius,
          ),
        radius = glowRadius,
        center = lampOrigin,
      )
      val lowerHearth = Offset(size.width * 0.22f, size.height * 0.48f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFFE89E4A).copy(alpha = 0.11f),
                Color.Transparent,
              ),
            center = lowerHearth,
            radius = size.width * 0.7f,
          ),
        radius = size.width * 0.7f,
        center = lowerHearth,
      )
    } else {
      // Sunlit Komorebi rays filtering through tree canopy
      val sunOrigin = Offset(size.width * 0.88f, size.height * 0.04f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFFFFF0B8).copy(alpha = 0.50f * flicker),
                Color(0xFFE2F1D8).copy(alpha = 0.20f),
                Color.Transparent,
              ),
            center = sunOrigin,
            radius = size.width * 0.85f,
          ),
        radius = size.width * 0.85f,
        center = sunOrigin,
      )

      val rayOne =
        Path().apply {
          moveTo(size.width * 0.65f, 0f)
          lineTo(size.width * 1.0f, 0f)
          lineTo(size.width * 0.48f, size.height * 0.58f)
          lineTo(size.width * 0.22f, size.height * 0.52f)
          close()
        }
      drawPath(
        path = rayOne,
        brush =
          Brush.verticalGradient(
            listOf(Color(0xFFFFF8D6).copy(alpha = 0.28f), Color.Transparent)
          ),
      )

      val rayTwo =
        Path().apply {
          moveTo(size.width * 0.35f, 0f)
          lineTo(size.width * 0.56f, 0f)
          lineTo(size.width * 0.08f, size.height * 0.42f)
          lineTo(0f, size.height * 0.28f)
          close()
        }
      drawPath(
        path = rayTwo,
        brush =
          Brush.verticalGradient(
            listOf(Color(0xFFFFF8D6).copy(alpha = 0.20f), Color.Transparent)
          ),
      )
    }
  }
}

@Composable
fun SwingingLanternToggle(
  isLanternNight: Boolean,
  onToggle: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "lantern_swing")
  val swayAngle by
    infiniteTransition.animateFloat(
      initialValue = -5.5f,
      targetValue = 5.5f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "sway_angle",
    )
  val glowPulse by
    infiniteTransition.animateFloat(
      initialValue = 0.82f,
      targetValue = 1.15f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "glow_pulse",
    )

  val haptics = LocalHapticFeedback.current
  var tapSpinCount by remember { mutableIntStateOf(0) }
  val tapBounce by
    animateFloatAsState(
      targetValue = if (tapSpinCount % 2 == 1) 1.0f else 0.0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      label = "lantern_tap_bounce",
    )

  val surfaceColor =
    if (isLanternNight) Color(0xFF2D241B).copy(alpha = 0.94f)
    else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
  val borderColor =
    if (isLanternNight) Color(0xFFF5BA62).copy(alpha = 0.72f)
    else MaterialTheme.colorScheme.outlineVariant

  Surface(
    shape = CircleShape,
    color = surfaceColor,
    border = BorderStroke(1.2.dp, borderColor),
    shadowElevation = if (isLanternNight) 6.dp else 2.dp,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(CircleShape)
        .clickable(
          role = Role.Switch,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            tapSpinCount++
            onToggle()
          },
        )
        .semantics {
          contentDescription =
            if (isLanternNight) "Lantern Night theme active, tap to switch to Meadow Day"
            else "Meadow Day theme active, tap to switch to Lantern Night"
        }
        .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
      Canvas(
        modifier =
          Modifier.size(32.dp).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 0.08f)
            rotationZ = swayAngle + (tapBounce * 10f - 5f)
          }
      ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        if (isLanternNight) {
          // Warm radial lantern aura
          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    Color(0xFFFFD97D).copy(alpha = 0.65f),
                    Color(0xFFF5A43C).copy(alpha = 0.25f),
                    Color.Transparent,
                  ),
                center = Offset(cx, h * 0.56f),
                radius = w * 0.55f * glowPulse,
              ),
            radius = w * 0.55f * glowPulse,
            center = Offset(cx, h * 0.56f),
          )
          // Hanging cord
          drawLine(
            color = Color(0xFFD6B98C),
            start = Offset(cx, 1.dp.toPx()),
            end = Offset(cx, h * 0.22f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
          )
          // Wooden lantern cap
          drawRoundRect(
            color = Color(0xFF5A3D22),
            topLeft = Offset(w * 0.28f, h * 0.21f),
            size = Size(w * 0.44f, h * 0.09f),
            cornerRadius = CornerRadius(3f, 3f),
          )
          // Glowing paper body
          drawRoundRect(
            brush =
              Brush.verticalGradient(
                listOf(Color(0xFFFFF3C4), Color(0xFFF6B756), Color(0xFFE08C34))
              ),
            topLeft = Offset(w * 0.23f, h * 0.29f),
            size = Size(w * 0.54f, h * 0.46f),
            cornerRadius = CornerRadius(12f, 12f),
          )
          // Paper ribs
          drawLine(
            color = Color(0xFFB5671C).copy(alpha = 0.45f),
            start = Offset(w * 0.25f, h * 0.44f),
            end = Offset(w * 0.75f, h * 0.44f),
            strokeWidth = 1.dp.toPx(),
          )
          drawLine(
            color = Color(0xFFB5671C).copy(alpha = 0.45f),
            start = Offset(w * 0.25f, h * 0.59f),
            end = Offset(w * 0.75f, h * 0.59f),
            strokeWidth = 1.dp.toPx(),
          )
          // Bottom cap & tiny tassel
          drawRoundRect(
            color = Color(0xFF5A3D22),
            topLeft = Offset(w * 0.30f, h * 0.74f),
            size = Size(w * 0.40f, h * 0.08f),
            cornerRadius = CornerRadius(3f, 3f),
          )
          drawLine(
            color = Color(0xFFF5BA62),
            start = Offset(cx, h * 0.82f),
            end = Offset(cx, h * 0.94f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
          )
        } else {
          // Sunlit meadow charm (warm sun + sprout leaf)
          val sunCenter = Offset(cx, h * 0.5f)
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(Color(0xFFFDE598), Color(0xFFF2BE54), Color.Transparent),
                center = sunCenter,
                radius = w * 0.46f * glowPulse,
              ),
            radius = w * 0.46f * glowPulse,
            center = sunCenter,
          )
          drawCircle(
            color = Color(0xFFE3A22F),
            radius = w * 0.24f,
            center = sunCenter,
          )
          // Cute crescent/leaf accent
          for (i in 0 until 8) {
            val rayAngle = (i * 45.0) * (PI / 180.0)
            val r1 = w * 0.30f
            val r2 = w * 0.39f
            drawLine(
              color = Color(0xFFC58216),
              start = Offset(cx + (cos(rayAngle) * r1).toFloat(), h * 0.5f + (sin(rayAngle) * r1).toFloat()),
              end = Offset(cx + (cos(rayAngle) * r2).toFloat(), h * 0.5f + (sin(rayAngle) * r2).toFloat()),
              strokeWidth = 1.8.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }
  }
}

enum class PokoMood {
  CALM,
  HAPPY,
  COZY_NIGHT,
}

@Composable
fun GhibliSpiritMascot(
  isLanternNight: Boolean,
  isExcited: Boolean = false,
  mood: PokoMood = PokoMood.CALM,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "spirit_bob")
  val bobY by
    transition.animateFloat(
      initialValue = -2.5f,
      targetValue = 2.5f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "bob_y",
    )

  var isBlinking by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(3400L)
      isBlinking = true
      delay(150L)
      isBlinking = false
      if ((0..2).random() == 0) {
        delay(220L)
        isBlinking = true
        delay(130L)
        isBlinking = false
      }
    }
  }

  val hopScale by
    animateFloatAsState(
      targetValue = if (isExcited) 1.14f else 1.0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "spirit_hop",
    )

  Canvas(
    modifier =
      modifier
        .size(44.dp)
        .graphicsLayer {
          translationY = bobY.dp.toPx()
          scaleX = hopScale
          scaleY = hopScale
        }
  ) {
    val w = size.width
    val h = size.height
    val cx = w * 0.46f
    val bodyCy = h * 0.58f

    // Soft ambient aura in Lantern Night
    if (isLanternNight) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFF5BA62).copy(alpha = 0.35f), Color.Transparent),
            center = Offset(w * 0.80f, h * 0.56f),
            radius = w * 0.35f,
          ),
        radius = w * 0.35f,
        center = Offset(w * 0.80f, h * 0.56f),
      )
    }

    // Little leaf sprout on head
    val stemPath =
      Path().apply {
        moveTo(cx, h * 0.30f)
        quadraticTo(cx - w * 0.04f, h * 0.16f, cx + w * 0.06f, h * 0.11f)
      }
    drawPath(
      path = stemPath,
      color = if (isLanternNight) Color(0xFF97CA9C) else Color(0xFF3E6F49),
      style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )
    drawOval(
      color = if (isLanternNight) Color(0xFF97CA9C) else Color(0xFF569463),
      topLeft = Offset(cx + w * 0.03f, h * 0.06f),
      size = Size(w * 0.22f, h * 0.12f),
    )

    // Round Ghibli forest spirit body (chubby teardrop / kodama pebble)
    val bodyColor = if (isLanternNight) Color(0xFFF6EAD4) else Color(0xFFFAF6EC)
    val bodyBorder = if (isLanternNight) Color(0xFFF5BA62) else Color(0xFF47724F)
    drawOval(
      color = bodyColor,
      topLeft = Offset(w * 0.14f, h * 0.28f),
      size = Size(w * 0.64f, h * 0.60f),
    )
    drawOval(
      color = bodyBorder,
      topLeft = Offset(w * 0.14f, h * 0.28f),
      size = Size(w * 0.64f, h * 0.60f),
      style = Stroke(width = 1.6.dp.toPx()),
    )

    // Rosy cheeks
    drawCircle(
      color = Color(0xFFE78E96).copy(alpha = 0.55f),
      radius = w * 0.055f,
      center = Offset(w * 0.29f, bodyCy + h * 0.05f),
    )
    drawCircle(
      color = Color(0xFFE78E96).copy(alpha = 0.55f),
      radius = w * 0.055f,
      center = Offset(w * 0.63f, bodyCy + h * 0.05f),
    )

    // Eyes (happy arcs, serene night curve, blinking, or bright eyes)
    val eyeInk = Color(0xFF212C24)
    val showHappyEyes = isExcited || mood == PokoMood.HAPPY
    if (isBlinking) {
      drawLine(
        color = eyeInk,
        start = Offset(w * 0.31f, bodyCy - h * 0.02f),
        end = Offset(w * 0.39f, bodyCy - h * 0.02f),
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = eyeInk,
        start = Offset(w * 0.53f, bodyCy - h * 0.02f),
        end = Offset(w * 0.61f, bodyCy - h * 0.02f),
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
      )
    } else if (showHappyEyes) {
      drawArc(
        color = eyeInk,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.30f, bodyCy - h * 0.06f),
        size = Size(w * 0.10f, h * 0.07f),
        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round),
      )
      drawArc(
        color = eyeInk,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.52f, bodyCy - h * 0.06f),
        size = Size(w * 0.10f, h * 0.07f),
        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round),
      )
    } else if (mood == PokoMood.COZY_NIGHT && isLanternNight) {
      drawArc(
        color = eyeInk,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.30f, bodyCy - h * 0.04f),
        size = Size(w * 0.10f, h * 0.06f),
        style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round),
      )
      drawArc(
        color = eyeInk,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.52f, bodyCy - h * 0.04f),
        size = Size(w * 0.10f, h * 0.06f),
        style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round),
      )
    } else {
      drawCircle(color = eyeInk, radius = w * 0.042f, center = Offset(w * 0.35f, bodyCy - h * 0.02f))
      drawCircle(color = eyeInk, radius = w * 0.042f, center = Offset(w * 0.57f, bodyCy - h * 0.02f))
      drawCircle(
        color = Color.White,
        radius = w * 0.015f,
        center = Offset(w * 0.34f, bodyCy - h * 0.035f),
      )
      drawCircle(
        color = Color.White,
        radius = w * 0.015f,
        center = Offset(w * 0.56f, bodyCy - h * 0.035f),
      )
    }

    // Tiny smile
    drawArc(
      color = eyeInk,
      startAngle = 15f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(cx - w * 0.06f, bodyCy),
      size = Size(w * 0.12f, h * 0.08f),
      style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
    )

    // Tiny glowing lantern held on the right in Lantern Night
    if (isLanternNight) {
      drawLine(
        color = Color(0xFF7A5630),
        start = Offset(w * 0.72f, h * 0.52f),
        end = Offset(w * 0.84f, h * 0.48f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawRoundRect(
        color = Color(0xFFF6B756),
        topLeft = Offset(w * 0.77f, h * 0.50f),
        size = Size(w * 0.15f, h * 0.20f),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawCircle(
        color = Color(0xFFFFF5D1),
        radius = w * 0.035f,
        center = Offset(w * 0.845f, h * 0.60f),
      )
    }
  }
}

@Composable
fun SpiritWhisperBanner(
  isLanternNight: Boolean,
  whispers: List<String>,
  mood: PokoMood = if (isLanternNight) PokoMood.COZY_NIGHT else PokoMood.CALM,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  var index by remember { mutableIntStateOf(0) }
  var excited by remember { mutableStateOf(false) }

  LaunchedEffect(excited) {
    if (excited) {
      delay(450L)
      excited = false
    }
  }

  val message = whispers.getOrElse(index % whispers.size.coerceAtLeast(1)) { "Peaceful meadow day!" }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color =
      if (isLanternNight) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (isLanternNight) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          index = (index + 1) % whispers.size.coerceAtLeast(1)
          excited = true
        }
        .testTag("spirit_whisper_banner"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GhibliSpiritMascot(
        isLanternNight = isLanternNight,
        isExcited = excited,
        mood = if (excited) PokoMood.HAPPY else mood,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isLanternNight) "Poko's Lantern Note" else "Poko's Meadow Note",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        AnimatedContent(
          targetState = message,
          transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
          label = "spirit_whisper_text",
        ) { text ->
          Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          text = "Tap",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }
  }
}

fun Modifier.bouncyPressScale(): Modifier =
  composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by
      animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bouncy_press",
      )
    this.graphicsLayer {
      scaleX = scale
      scaleY = scale
    }
  }

@Composable
fun BreathingContainer(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val transition = rememberInfiniteTransition(label = "breathing")
  val scale by
    transition.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.010f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "breathing_scale",
    )
  Box(modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }) { content() }
}

@Composable
fun AnimatedPesoText(
  targetCentavos: Long,
  style: TextStyle,
  color: Color,
  modifier: Modifier = Modifier,
  includeSign: Boolean = false,
) {
  val animatedValue by
    animateFloatAsState(
      targetValue = targetCentavos.toFloat(),
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "peso_roll",
    )
  Text(
    text = CurrencyFormatter.formatPeso(animatedValue.roundToLong(), includeSign = includeSign),
    style = style,
    color = color,
    modifier = modifier,
  )
}

@Composable
fun SproutProgressRing(
  progress: Float,
  ringColor: Color,
  trackColor: Color,
  iconTint: Color,
  size: Dp = 64.dp,
  strokeWidth: Dp = 6.dp,
  modifier: Modifier = Modifier,
) {
  val clamped = progress.coerceIn(0f, 1f)
  val animatedSweep by
    animateFloatAsState(
      targetValue = clamped * 360f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "sprout_sweep",
    )
  val iconScale by
    animateFloatAsState(
      targetValue = 0.85f + (clamped * 0.25f),
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "sprout_scale",
    )

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(size)) {
      val strokePx = strokeWidth.toPx()
      val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
      val topLeft = Offset(strokePx / 2f, strokePx / 2f)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      drawArc(
        color = ringColor,
        startAngle = -90f,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
    Icon(
      imageVector = if (clamped >= 1f) Icons.Rounded.Spa else Icons.Rounded.Eco,
      contentDescription = null,
      tint = iconTint,
      modifier =
        Modifier.size(size * 0.42f).graphicsLayer {
          scaleX = iconScale
          scaleY = iconScale
        },
    )
  }
}

@Composable
fun StaggeredEntrance(
  index: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay((index.coerceAtMost(8) * 28L))
    visible = true
  }
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter =
      fadeIn(animationSpec = tween(220)) +
        slideInVertically(
          initialOffsetY = { it / 6 },
          animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        ),
  ) {
    content()
  }
}

@Composable
fun SectionHeading(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (!subtitle.isNullOrBlank()) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
fun KomorebiCelebrationBurst(
  triggerKey: Int,
  isLanternNight: Boolean,
  modifier: Modifier = Modifier,
) {
  val progress = remember { Animatable(1f) }

  LaunchedEffect(triggerKey) {
    if (triggerKey > 0) {
      progress.snapTo(0f)
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
      )
    }
  }

  val t = progress.value
  if (triggerKey <= 0 || t >= 1f) return

  Canvas(modifier = modifier.fillMaxSize()) {
    val origin = Offset(size.width * 0.5f, size.height * 0.78f)
    val particleCount = 16
    val fade = (1f - t).coerceIn(0f, 1f)

    for (i in 0 until particleCount) {
      val spreadAngle = (-150f + (i * (120f / (particleCount - 1)))) * (PI / 180.0)
      val speedFactor = 0.65f + (i % 4) * 0.18f
      val dist = size.minDimension * 0.55f * speedFactor * t
      val gravity = (t * t) * 70.dp.toPx()
      val px = origin.x + (cos(spreadAngle) * dist).toFloat()
      val py = origin.y + (sin(spreadAngle) * dist).toFloat() + gravity

      if (isLanternNight) {
        val color =
          when (i % 3) {
            0 -> Color(0xFFFFD875)
            1 -> Color(0xFFF5BA62)
            else -> Color(0xFFFFF3C4)
          }
        val r = (4.5f + (i % 3) * 1.5f).dp.toPx()
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(color.copy(alpha = 0.75f * fade), Color.Transparent),
              center = Offset(px, py),
              radius = r * 2.5f,
            ),
          radius = r * 2.5f,
          center = Offset(px, py),
        )
        drawCircle(
          color = Color(0xFFFFF9E2).copy(alpha = fade),
          radius = r * 0.7f,
          center = Offset(px, py),
        )
      } else {
        val color =
          when (i % 3) {
            0 -> Color(0xFF5FA56C)
            1 -> Color(0xFFE5959F)
            else -> Color(0xFFE3B34C)
          }
        val leafLen = (11f + (i % 3) * 2f).dp.toPx()
        val leafW = 5.dp.toPx()
        val rotRad = (t * 220f + i * 35f) * (PI / 180.0)
        val c = cos(rotRad).toFloat()
        val s = sin(rotRad).toFloat()
        fun pt(lx: Float, ly: Float) = Offset(px + lx * c - ly * s, py + lx * s + ly * c)
        val p0 = pt(-leafLen * 0.5f, 0f)
        val p1 = pt(0f, -leafW)
        val p2 = pt(leafLen * 0.5f, 0f)
        val p3 = pt(0f, leafW)
        val path =
          Path().apply {
            moveTo(p0.x, p0.y)
            quadraticTo(p1.x, p1.y, p2.x, p2.y)
            quadraticTo(p3.x, p3.y, p0.x, p0.y)
            close()
          }
        drawPath(path, color = color.copy(alpha = 0.88f * fade))
      }
    }
  }
}

@Composable
fun PokoToastPill(
  message: String,
  isCelebration: Boolean,
  mood: PokoMood,
  isLanternNight: Boolean,
  modifier: Modifier = Modifier,
  onUndoClick: (() -> Unit)? = null,
) {
  val haptics = LocalHapticFeedback.current
  val bgColor =
    when {
      isCelebration && isLanternNight -> Color(0xFF332619)
      isCelebration -> MaterialTheme.colorScheme.primaryContainer
      isLanternNight -> Color(0xFF28221D)
      else -> MaterialTheme.colorScheme.surface
    }
  val borderColor =
    when {
      isCelebration -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
      isLanternNight -> MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
      else -> MaterialTheme.colorScheme.outlineVariant
    }
  val textColor =
    if (isCelebration && !isLanternNight) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = bgColor,
    border = BorderStroke(1.2.dp, borderColor),
    shadowElevation = if (isLanternNight) 8.dp else 5.dp,
    modifier = modifier.widthIn(max = 460.dp),
  ) {
    Row(
      modifier = Modifier.padding(start = 10.dp, end = if (onUndoClick != null) 8.dp else 14.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      GhibliSpiritMascot(
        isLanternNight = isLanternNight,
        isExcited = isCelebration,
        mood = mood,
        modifier = Modifier.size(34.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = textColor,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      if (onUndoClick != null) {
        TextButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onUndoClick()
          },
          modifier = Modifier.testTag("toast_undo_button"),
        ) {
          Text(
            text = "Undo",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      } else if (isCelebration) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
