package com.example.ui.components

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.IconKey
import com.example.ui.theme.PastelSwatchColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class GoalPlantStage(val label: String) {
  SEEDLING("Seedling"),
  SPROUT("Sprouting"),
  SAPLING("Growing Leaves"),
  BUDDING("Budding"),
  FULL_BLOOM("Full Bloom!"),
}

enum class GoalPlantSpecies(
  val displayName: String,
  val shortName: String,
  val tagline: String,
) {
  SUNFLOWER("Sunflower", "Sunflower", "Sunny golden petals turning toward bright days"),
  SAKURA_TREE("Blossom Tree", "Blossom", "Cozy courtyard tree bursting with soft blossoms"),
  TULIP("Tulip", "Tulip", "Graceful sculpted petals opening in morning light"),
  LOTUS("Water Lotus", "Lotus", "Serene pond bloom rising above mossy lily pads"),
  LAVENDER("Lavender", "Lavender", "Swaying fragrant spikes of meadow lavender"),
  FOREST_OAK("Camphor Tree", "Forest Oak", "Ancient spirit-woods oak with glowing acorns"),
  MEADOW_DAISY("Meadow Flower", "Daisy", "Airy six-petal wildflower dancing in the breeze"),
  CACTUS_BLOOM("Cactus Bloom", "Cactus", "Resilient desert sprout crowned with a bright bloom"),
}

fun goalPlantStage(progress: Float): GoalPlantStage {
  val p = progress.coerceIn(0f, 1f)
  return when {
    p <= 0f -> GoalPlantStage.SEEDLING
    p < 0.28f -> GoalPlantStage.SPROUT
    p < 0.62f -> GoalPlantStage.SAPLING
    p < 1.0f -> GoalPlantStage.BUDDING
    else -> GoalPlantStage.FULL_BLOOM
  }
}

fun String.toGoalPlantSpecies(): GoalPlantSpecies =
  GoalPlantSpecies.entries.firstOrNull { it.name == this }
    ?: when (this) {
      IconKey.SELF_CARE.name, IconKey.SPARKLE.name, IconKey.FAMILY.name -> GoalPlantSpecies.MEADOW_DAISY
      else -> GoalPlantSpecies.SAKURA_TREE
    }

@Composable
fun GhibliGoalPlantTerrarium(
  progress: Float,
  swatch: PastelSwatchColors,
  species: GoalPlantSpecies = GoalPlantSpecies.SAKURA_TREE,
  isLanternNight: Boolean = false,
  modifier: Modifier = Modifier,
  width: Dp = 98.dp,
  height: Dp = 114.dp,
) {
  val clamped = progress.coerceIn(0f, 1f)
  val stage = goalPlantStage(clamped)
  val isFullBloom = clamped >= 1f

  val skyColors =
    if (isLanternNight) {
      if (isFullBloom) {
        listOf(Color(0xFF282019), Color(0xFF342719), Color(0xFF1F2B21))
      } else {
        listOf(Color(0xFF171B24), Color(0xFF1F2329), Color(0xFF1A251D))
      }
    } else {
      if (isFullBloom) {
        listOf(Color(0xFFFFF2CF), Color(0xFFEAF5E2), Color(0xFFD6ECD2))
      } else {
        listOf(Color(0xFFE2F0F6), Color(0xFFF6F8EE), Color(0xFFE3F0DC))
      }
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    border =
      BorderStroke(
        width = if (isFullBloom) 1.5.dp else 1.dp,
        color =
          if (isFullBloom) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      modifier
        .size(width = width, height = height)
        .semantics {
          contentDescription = "${species.displayName} stage: ${stage.label}"
        },
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .clip(RoundedCornerShape(18.dp))
          .background(Brush.verticalGradient(skyColors)),
      contentAlignment = Alignment.Center,
    ) {
      GhibliGoalPlantCanvas(
        progress = clamped,
        blossomColor = swatch.chartFill,
        blossomHighlight = swatch.pillBg,
        species = species,
        isLanternNight = isLanternNight,
        modifier = Modifier.fillMaxSize().padding(4.dp),
      )
    }
  }
}

@Composable
fun GhibliGoalPlantCanvas(
  progress: Float,
  blossomColor: Color,
  blossomHighlight: Color,
  species: GoalPlantSpecies,
  isLanternNight: Boolean,
  modifier: Modifier = Modifier,
) {
  val clamped = progress.coerceIn(0f, 1f)
  val animatedProgress by
    animateFloatAsState(
      targetValue = clamped,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "plant_growth_progress",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "plant_motion")
  val sway by
    infiniteTransition.animateFloat(
      initialValue = -1f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "wind_sway",
    )
  val shimmer by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 6000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "bloom_shimmer",
    )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val potTopY = h * 0.77f
    val p = animatedProgress.coerceIn(0f, 1f)
    val isFullBloom = p >= 0.995f
    val breeze = sway * (2.5f + 2.5f * p) * (w / 100f)

    // Warm sun / lantern halo behind plant
    val haloRadius = w * (0.28f + 0.24f * p)
    val haloCenter = Offset(cx, h * (0.62f - 0.22f * p))
    val haloColor =
      if (isLanternNight) Color(0xFFF6BA5C).copy(alpha = 0.14f + 0.20f * p)
      else Color(0xFFFFE594).copy(alpha = 0.25f + 0.30f * p)
    drawCircle(
      brush = Brush.radialGradient(listOf(haloColor, Color.Transparent), center = haloCenter, radius = haloRadius),
      radius = haloRadius,
      center = haloCenter,
    )

    // Cozy terracotta pot (or ceramic water bowl for Water Lotus)
    val potTopW = if (species == GoalPlantSpecies.LOTUS) w * 0.54f else w * 0.48f
    val potBotW = if (species == GoalPlantSpecies.LOTUS) w * 0.38f else w * 0.34f
    val potBottomY = h * 0.94f
    val potPath =
      Path().apply {
        moveTo(cx - potTopW * 0.5f, potTopY)
        lineTo(cx + potTopW * 0.5f, potTopY)
        lineTo(cx + potBotW * 0.5f, potBottomY)
        lineTo(cx - potBotW * 0.5f, potBottomY)
        close()
      }
    val potBrush =
      if (species == GoalPlantSpecies.LOTUS) {
        Brush.verticalGradient(listOf(Color(0xFF6B9A9E), Color(0xFF476F75)))
      } else {
        Brush.verticalGradient(listOf(Color(0xFFC87D5A), Color(0xFF9E5A3C)))
      }
    drawPath(path = potPath, brush = potBrush)

    val rimColor = if (species == GoalPlantSpecies.LOTUS) Color(0xFF82B3B7) else Color(0xFFD68D6A)
    drawRoundRect(
      color = rimColor,
      topLeft = Offset(cx - potTopW * 0.55f, potTopY - 4.dp.toPx()),
      size = Size(potTopW * 1.10f, 6.dp.toPx()),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )

    val soilColor =
      when {
        species == GoalPlantSpecies.LOTUS -> if (isLanternNight) Color(0xFF284D56) else Color(0xFF5FA6B5)
        species == GoalPlantSpecies.CACTUS_BLOOM -> if (isLanternNight) Color(0xFF5A4E3C) else Color(0xFFD1B38A)
        isLanternNight -> Color(0xFF3E5E43)
        else -> Color(0xFF5D8F5E)
      }
    drawOval(
      color = soilColor,
      topLeft = Offset(cx - potTopW * 0.44f, potTopY - 7.dp.toPx()),
      size = Size(potTopW * 0.88f, 9.dp.toPx()),
    )

    val groundY = potTopY - 3.dp.toPx()

    if (p <= 0.01f) {
      // Resting golden seed ready to be watered
      drawOval(
        color = Color(0xFFDAA95C),
        topLeft = Offset(cx - 5.dp.toPx(), groundY - 6.dp.toPx()),
        size = Size(10.dp.toPx(), 7.dp.toPx()),
      )
      drawOval(
        color = Color(0xFFFFF1C9),
        topLeft = Offset(cx - 3.dp.toPx(), groundY - 5.dp.toPx()),
        size = Size(4.dp.toPx(), 3.dp.toPx()),
      )
      return@Canvas
    }

    val palette =
      PlantPalette(
        leafDeep = if (isLanternNight) Color(0xFF4D8A5A) else Color(0xFF3F774B),
        leafMid = if (isLanternNight) Color(0xFF6FAF7A) else Color(0xFF5D9E67),
        leafLight = if (isLanternNight) Color(0xFF93D19B) else Color(0xFF83C285),
        bark = if (isLanternNight) Color(0xFF8D6545) else Color(0xFF6F4D34),
        blossom = blossomColor,
        highlight = blossomHighlight,
      )

    when (species) {
      GoalPlantSpecies.SUNFLOWER -> drawSunflowerPlant(cx, groundY, w, h, p, sway, breeze, shimmer, palette)
      GoalPlantSpecies.SAKURA_TREE -> drawSakuraOrForestTree(cx, groundY, w, h, p, sway, breeze, palette, isCamphorOak = false)
      GoalPlantSpecies.TULIP -> drawTulipPlant(cx, groundY, w, h, p, sway, breeze, palette)
      GoalPlantSpecies.LOTUS -> drawLotusPlant(cx, groundY, w, h, p, breeze, palette)
      GoalPlantSpecies.LAVENDER -> drawLavenderPlant(cx, groundY, w, h, p, sway, breeze, palette)
      GoalPlantSpecies.FOREST_OAK -> drawSakuraOrForestTree(cx, groundY, w, h, p, sway, breeze, palette, isCamphorOak = true)
      GoalPlantSpecies.MEADOW_DAISY -> drawMeadowDaisyPlant(cx, groundY, w, h, p, sway, breeze, shimmer, palette)
      GoalPlantSpecies.CACTUS_BLOOM -> drawCactusBloomPlant(cx, groundY, w, h, p, breeze, palette)
    }

    // Floating pollen / firefly sparkles when reaching full bloom
    if (isFullBloom) {
      val sparkleSpots =
        listOf(
          Triple(0.22f, 0.24f, 0f),
          Triple(0.80f, 0.22f, 1.8f),
          Triple(0.18f, 0.48f, 3.3f),
          Triple(0.84f, 0.46f, 4.9f),
        )
      sparkleSpots.forEach { (fx, fy, offset) ->
        val pulse = ((sin(shimmer + offset) + 1f) * 0.5f).coerceIn(0.2f, 1f)
        val sx = w * fx + cos(shimmer + offset) * 2.5f.dp.toPx()
        val sy = h * fy + sin(shimmer + offset) * 2.5f.dp.toPx()
        val sr = (2.2f + 1.6f * pulse).dp.toPx()
        val glowCol = if (isLanternNight) Color(0xFFFFD873) else Color(0xFFFFF5B8)
        drawCircle(
          color = glowCol.copy(alpha = 0.85f * pulse),
          radius = sr,
          center = Offset(sx, sy),
        )
      }
    }
  }
}
