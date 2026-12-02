package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class PlantPalette(
  val leafDeep: Color,
  val leafMid: Color,
  val leafLight: Color,
  val bark: Color,
  val blossom: Color,
  val highlight: Color,
)

internal fun DrawScope.drawSunflowerPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  sway: Float,
  breeze: Float,
  shimmer: Float,
  palette: PlantPalette,
) {
  val stemGrowth = (p / 0.62f).coerceIn(0.20f, 1f)
  val tipY = groundY - (h * 0.45f * stemGrowth)
  val tipX = cx + breeze * 0.9f

  val stemPath =
    Path().apply {
      moveTo(cx, groundY)
      quadraticTo(cx - breeze * 0.3f, (groundY + tipY) * 0.56f, tipX, tipY)
    }
  drawPath(
    path = stemPath,
    color = palette.leafDeep,
    style = Stroke(width = (3.0f + 1.6f * stemGrowth).dp.toPx(), cap = StrokeCap.Round),
  )

  val leafProg = ((p - 0.05f) / 0.45f).coerceIn(0f, 1f)
  if (leafProg > 0f) {
    val midY = groundY - (groundY - tipY) * 0.45f
    val midX = (cx + tipX) * 0.5f
    drawLeaf(
      anchor = Offset(midX, midY),
      angleDeg = -138f + sway * 4f,
      length = (18f * leafProg) * (w / 100f),
      width = (9.5f * leafProg) * (w / 100f),
      color = palette.leafMid,
    )
    if (p >= 0.16f) {
      drawLeaf(
        anchor = Offset(midX, midY - 4.dp.toPx()),
        angleDeg = -38f + sway * 4f,
        length = (18f * leafProg) * (w / 100f),
        width = (9.5f * leafProg) * (w / 100f),
        color = palette.leafLight,
      )
    }
  }

  val headCenter = Offset(tipX, tipY)
  val budProg = ((p - 0.20f) / 0.34f).coerceIn(0f, 1f)
  val bloomProg = ((p - 0.48f) / 0.52f).coerceIn(0f, 1f)
  val sunGold = lerp(Color(0xFFF6B93B), palette.blossom, 0.16f)
  val sunBright = lerp(Color(0xFFFFE169), palette.highlight, 0.16f)

  if (bloomProg <= 0.05f) {
    val budR = (4.5f + 5.2f * budProg) * (w / 100f)
    drawCircle(color = sunGold.copy(alpha = 0.9f), radius = budR, center = headCenter)
    drawLeaf(
      anchor = Offset(tipX, tipY + budR * 0.5f),
      angleDeg = -118f,
      length = budR * 1.8f,
      width = budR * 0.7f,
      color = palette.leafDeep,
    )
    drawLeaf(
      anchor = Offset(tipX, tipY + budR * 0.5f),
      angleDeg = -62f,
      length = budR * 1.8f,
      width = budR * 0.7f,
      color = palette.leafMid,
    )
  } else {
    val petalCount = if (p >= 0.80f) 14 else 10
    val petalLen = (12.5f + 10.5f * bloomProg) * (w / 100f)
    val petalWidth = (4.2f + 2.8f * bloomProg) * (w / 100f)
    val spinOffset = if (p >= 0.995f) sin(shimmer) * 4f else 0f

    for (i in 0 until petalCount) {
      val deg = (i * (360f / petalCount)) + spinOffset - 90f
      drawPetal(
        center = headCenter,
        angleDeg = deg,
        length = petalLen,
        width = petalWidth,
        color = if (i % 2 == 0) sunGold else sunBright,
      )
    }
    val diskR = (6.2f + 4.4f * bloomProg) * (w / 100f)
    drawCircle(color = Color(0xFF5D3A21), radius = diskR, center = headCenter)
    drawCircle(color = Color(0xFF83512E), radius = diskR * 0.76f, center = headCenter)
    if (bloomProg > 0.4f) {
      for (i in 0 until 6) {
        val a = (i * 60.0 + 15.0) * (PI / 180.0)
        drawCircle(
          color = Color(0xFFF6C453),
          radius = diskR * 0.13f,
          center = Offset(
            headCenter.x + (cos(a) * diskR * 0.42f).toFloat(),
            headCenter.y + (sin(a) * diskR * 0.42f).toFloat(),
          ),
        )
      }
      drawCircle(color = Color(0xFFF6C453), radius = diskR * 0.14f, center = headCenter)
    }
  }
}

internal fun DrawScope.drawTulipPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  sway: Float,
  breeze: Float,
  palette: PlantPalette,
) {
  val stemGrowth = (p / 0.62f).coerceIn(0.20f, 1f)
  val tipY = groundY - (h * 0.44f * stemGrowth)
  val tipX = cx + breeze * 0.85f

  // Graceful upright tulip ribbon leaves hugging the base
  val leafProg = ((p - 0.04f) / 0.45f).coerceIn(0.18f, 1f)
  drawLeaf(
    anchor = Offset(cx - 2.dp.toPx(), groundY),
    angleDeg = -114f + sway * 3f,
    length = (26f * leafProg) * (w / 100f),
    width = (9.0f * leafProg) * (w / 100f),
    color = palette.leafDeep,
  )
  drawLeaf(
    anchor = Offset(cx + 2.dp.toPx(), groundY),
    angleDeg = -66f + sway * 3f,
    length = (25f * leafProg) * (w / 100f),
    width = (9.0f * leafProg) * (w / 100f),
    color = palette.leafMid,
  )

  val stemPath =
    Path().apply {
      moveTo(cx, groundY)
      quadraticTo(cx - breeze * 0.3f, (groundY + tipY) * 0.55f, tipX, tipY)
    }
  drawPath(
    path = stemPath,
    color = palette.leafMid,
    style = Stroke(width = (2.8f + 1.2f * stemGrowth).dp.toPx(), cap = StrokeCap.Round),
  )

  val tulipColor = lerp(Color(0xFFE9747D), palette.blossom, 0.58f)
  val tulipInner = lerp(Color(0xFFFFD8C9), palette.highlight, 0.58f)
  val bloomProg = ((p - 0.32f) / 0.68f).coerceIn(0f, 1f)
  val cupW = (8.5f + 10.5f * bloomProg) * (w / 100f)
  val cupH = (11f + 11f * bloomProg) * (w / 100f)
  val cupBase = Offset(tipX, tipY + 2.dp.toPx())

  if (bloomProg <= 0.15f) {
    // Closed slender tulip bud
    drawOval(
      color = palette.leafLight,
      topLeft = Offset(cupBase.x - cupW * 0.42f, cupBase.y - cupH),
      size = Size(cupW * 0.84f, cupH),
    )
    drawOval(
      color = tulipColor.copy(alpha = 0.75f),
      topLeft = Offset(cupBase.x - cupW * 0.28f, cupBase.y - cupH * 0.92f),
      size = Size(cupW * 0.56f, cupH * 0.7f),
    )
  } else {
    // Center inner petal
    drawPetal(
      center = Offset(cupBase.x, cupBase.y + 1.dp.toPx()),
      angleDeg = -90f,
      length = cupH * 1.05f,
      width = cupW * 0.72f,
      color = tulipInner,
    )
    // Left & right cupped outer petals
    val spread = 14f + 14f * bloomProg
    drawPetal(
      center = cupBase,
      angleDeg = -90f - spread,
      length = cupH * 0.98f,
      width = cupW * 0.68f,
      color = tulipColor,
    )
    drawPetal(
      center = cupBase,
      angleDeg = -90f + spread,
      length = cupH * 0.98f,
      width = cupW * 0.68f,
      color = tulipColor,
    )
    // Soft golden glow peeking at base of petals
    drawCircle(
      color = Color(0xFFF6C453).copy(alpha = 0.6f * bloomProg),
      radius = cupW * 0.18f,
      center = Offset(cupBase.x, cupBase.y - cupH * 0.22f),
    )
  }
}

internal fun DrawScope.drawLotusPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  breeze: Float,
  palette: PlantPalette,
) {
  // Serene lily pads resting on top of the soil
  val padW = (24f + 10f * p.coerceIn(0f, 1f)) * (w / 100f)
  drawOval(
    color = Color(0xFF4F8E65),
    topLeft = Offset(cx - padW * 0.92f, groundY - 4.5.dp.toPx()),
    size = Size(padW * 0.95f, 7.dp.toPx()),
  )
  drawOval(
    color = Color(0xFF69AA7A),
    topLeft = Offset(cx + padW * 0.02f, groundY - 3.5.dp.toPx()),
    size = Size(padW * 0.85f, 6.5.dp.toPx()),
  )

  val stemGrowth = (p / 0.60f).coerceIn(0.22f, 1f)
  val tipY = groundY - (h * 0.38f * stemGrowth)
  val tipX = cx + breeze * 0.65f
  drawLine(
    color = palette.leafDeep,
    start = Offset(cx, groundY - 1.dp.toPx()),
    end = Offset(tipX, tipY),
    strokeWidth = 2.8.dp.toPx(),
    cap = StrokeCap.Round,
  )

  val lotusOuter = lerp(Color(0xFFF29BB2), palette.blossom, 0.55f)
  val lotusInner = lerp(Color(0xFFFFE5EE), palette.highlight, 0.55f)
  val bloomProg = ((p - 0.30f) / 0.70f).coerceIn(0f, 1f)
  val base = Offset(tipX, tipY + 2.dp.toPx())
  val petalLen = (11f + 12f * bloomProg) * (w / 100f)
  val petalW = (5.2f + 4.8f * bloomProg) * (w / 100f)

  if (bloomProg <= 0.15f) {
    drawPetal(
      center = base,
      angleDeg = -90f,
      length = petalLen,
      width = petalW * 1.15f,
      color = lotusOuter.copy(alpha = 0.9f),
    )
  } else {
    // Back outer fan of lotus petals
    val angles = listOf(-142f, -118f, -90f, -62f, -38f)
    angles.forEachIndexed { idx, angle ->
      val spreadScale = 0.45f + 0.55f * bloomProg
      val adjusted = -90f + (angle + 90f) * spreadScale
      drawPetal(
        center = base,
        angleDeg = adjusted,
        length = petalLen * (if (idx == 2) 1.04f else 0.92f),
        width = petalW,
        color = lotusOuter,
      )
    }
    // Inner glowing petals + amber pod
    if (bloomProg > 0.35f) {
      val innerScale = ((bloomProg - 0.35f) / 0.65f).coerceIn(0f, 1f)
      listOf(-108f, -90f, -72f).forEach { ang ->
        val adjusted = -90f + (ang + 90f) * (0.4f + 0.6f * innerScale)
        drawPetal(
          center = base,
          angleDeg = adjusted,
          length = petalLen * 0.80f * innerScale,
          width = petalW * 0.85f,
          color = lotusInner,
        )
      }
      drawCircle(
        color = Color(0xFFF6C453),
        radius = (3.4f + 1.8f * innerScale) * (w / 100f),
        center = Offset(base.x, base.y - petalLen * 0.38f),
      )
    }
  }
}

internal fun DrawScope.drawLavenderPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  sway: Float,
  breeze: Float,
  palette: PlantPalette,
) {
  val sageLeaf = Color(0xFF7CA482)
  val stalkBase = Offset(cx, groundY)
  val sprigData =
    listOf(
      Triple(-18f, 0.84f, 0.25f),
      Triple(0f, 1.0f, 0.0f),
      Triple(18f, 0.80f, 0.35f),
    )

  // Silvery-sage basal tuft
  for (i in -2..2) {
    drawLeaf(
      anchor = stalkBase,
      angleDeg = -90f + i * 19f + sway * 2f,
      length = (14f + 6f * p) * (w / 100f),
      width = 3.8f * (w / 100f),
      color = if (i % 2 == 0) sageLeaf else palette.leafMid,
    )
  }

  val lavPrimary = lerp(Color(0xFF8C6EC9), palette.blossom, 0.35f)
  val lavHighlight = lerp(Color(0xFFD2C1F5), palette.highlight, 0.35f)

  sprigData.forEach { (leanDeg, heightScale, delay) ->
    val localP = ((p - delay * 0.45f) / (1f - delay * 0.45f)).coerceIn(0f, 1f)
    if (localP > 0.05f) {
      val stemLen = h * 0.47f * heightScale * (0.28f + 0.72f * (localP / 0.7f).coerceIn(0f, 1f))
      val rad = (-90f + leanDeg + sway * 3.5f) * (PI / 180.0)
      val tipX = cx + (cos(rad) * stemLen).toFloat() + breeze * 0.35f
      val tipY = groundY + (sin(rad) * stemLen).toFloat()

      drawLine(
        color = sageLeaf,
        start = stalkBase,
        end = Offset(tipX, tipY),
        strokeWidth = 2.0.dp.toPx(),
        cap = StrokeCap.Round,
      )

      val bloomProg = ((localP - 0.32f) / 0.68f).coerceIn(0f, 1f)
      if (bloomProg > 0f) {
        val tiers = (2 + (bloomProg * 4).toInt()).coerceIn(2, 6)
        for (t in 0 until tiers) {
          val frac = 0.56f + (t.toFloat() / tiers.toFloat()) * 0.44f
          val fx = cx + (tipX - cx) * frac
          val fy = groundY + (tipY - groundY) * frac
          val budR = (2.6f + 1.6f * bloomProg) * (w / 100f)
          drawCircle(color = lavPrimary, radius = budR, center = Offset(fx - budR * 0.65f, fy))
          drawCircle(color = lavPrimary, radius = budR, center = Offset(fx + budR * 0.65f, fy))
          drawCircle(color = lavHighlight, radius = budR * 0.85f, center = Offset(fx, fy - budR * 0.4f))
        }
      }
    }
  }
}

internal fun DrawScope.drawSakuraOrForestTree(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  sway: Float,
  breeze: Float,
  palette: PlantPalette,
  isCamphorOak: Boolean,
) {
  val trunkGrowth = (p / 0.55f).coerceIn(0.22f, 1f)
  val trunkTopY = groundY - (h * (if (isCamphorOak) 0.32f else 0.34f) * trunkGrowth)
  val trunkTopX = cx + breeze * 0.65f

  val trunkPath =
    Path().apply {
      moveTo(cx, groundY)
      quadraticTo(cx - 2.dp.toPx(), (groundY + trunkTopY) * 0.55f, trunkTopX, trunkTopY)
    }
  drawPath(
    path = trunkPath,
    color = palette.bark,
    style = Stroke(width = ((if (isCamphorOak) 4.2f else 3.2f) + 4.4f * trunkGrowth).dp.toPx(), cap = StrokeCap.Round),
  )

  if (p < 0.22f) {
    val sProg = (p / 0.22f).coerceIn(0.25f, 1f)
    drawLeaf(
      anchor = Offset(trunkTopX, trunkTopY),
      angleDeg = -140f + sway * 5f,
      length = (14f * sProg) * (w / 100f),
      width = (6.5f * sProg) * (w / 100f),
      color = palette.leafMid,
    )
    drawLeaf(
      anchor = Offset(trunkTopX, trunkTopY),
      angleDeg = -38f + sway * 5f,
      length = (14f * sProg) * (w / 100f),
      width = (6.5f * sProg) * (w / 100f),
      color = palette.leafLight,
    )
    return
  }

  val branchProg = ((p - 0.20f) / 0.35f).coerceIn(0f, 1f)
  val leftTip = Offset(trunkTopX - w * 0.16f * branchProg, trunkTopY - h * 0.08f * branchProg)
  val rightTip = Offset(trunkTopX + w * 0.17f * branchProg, trunkTopY - h * 0.07f * branchProg)
  drawLine(color = palette.bark, start = Offset(trunkTopX, trunkTopY + 3.dp.toPx()), end = leftTip, strokeWidth = 2.8.dp.toPx(), cap = StrokeCap.Round)
  drawLine(color = palette.bark, start = Offset(trunkTopX, trunkTopY + 3.dp.toPx()), end = rightTip, strokeWidth = 2.8.dp.toPx(), cap = StrokeCap.Round)

  val canopyScale = ((p - 0.18f) / 0.52f).coerceIn(0.35f, 1f)
  val crownCenter = Offset(trunkTopX + breeze * 0.35f, trunkTopY - h * 0.13f * canopyScale)
  val mainR = w * (if (isCamphorOak) 0.24f else 0.22f) * canopyScale
  val sideR = w * (if (isCamphorOak) 0.18f else 0.16f) * canopyScale

  drawCircle(color = palette.leafDeep, radius = sideR, center = Offset(leftTip.x, leftTip.y - 2.dp.toPx()))
  drawCircle(color = palette.leafDeep, radius = sideR, center = Offset(rightTip.x, rightTip.y - 2.dp.toPx()))
  drawCircle(color = palette.leafMid, radius = mainR, center = crownCenter)
  drawCircle(
    color = palette.leafLight.copy(alpha = 0.88f),
    radius = mainR * 0.72f,
    center = Offset(crownCenter.x - mainR * 0.16f, crownCenter.y - mainR * 0.22f),
  )

  val ornamentProg = ((p - 0.38f) / 0.62f).coerceIn(0f, 1f)
  if (ornamentProg > 0f) {
    val spots =
      listOf(
        Offset(crownCenter.x - mainR * 0.52f, crownCenter.y - mainR * 0.24f),
        Offset(crownCenter.x + mainR * 0.45f, crownCenter.y - mainR * 0.32f),
        Offset(crownCenter.x, crownCenter.y - mainR * 0.62f),
        Offset(leftTip.x - sideR * 0.28f, leftTip.y - sideR * 0.25f),
        Offset(rightTip.x + sideR * 0.26f, rightTip.y - sideR * 0.20f),
        Offset(crownCenter.x - mainR * 0.12f, crownCenter.y + mainR * 0.25f),
        Offset(crownCenter.x + mainR * 0.55f, crownCenter.y + mainR * 0.18f),
      )
    val count = (1 + (ornamentProg * (spots.size - 1)).toInt()).coerceIn(1, spots.size)

    if (isCamphorOak) {
      // Glowing golden acorns & woodland spirit lights nestled in the oak canopy
      val acornSize = (2.8f + 2.4f * ornamentProg) * (w / 100f)
      for (i in 0 until count) {
        val pt = spots[i]
        drawCircle(color = Color(0xFFF6C453), radius = acornSize, center = pt)
        drawArc(
          color = palette.bark,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(pt.x - acornSize * 1.15f, pt.y - acornSize * 1.15f),
          size = Size(acornSize * 2.3f, acornSize * 1.4f),
        )
      }
    } else {
      val flowerR = (3.4f + 4.6f * ornamentProg) * (w / 100f)
      for (i in 0 until count) {
        drawMiniBlossom(
          center = spots[i],
          radius = flowerR,
          petalColor = if (i % 2 == 0) palette.blossom else palette.highlight,
          centerColor = Color(0xFFF6C453),
          openFactor = ornamentProg,
        )
      }
    }
  }
}

internal fun DrawScope.drawMeadowDaisyPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  sway: Float,
  breeze: Float,
  shimmer: Float,
  palette: PlantPalette,
) {
  val stemGrowth = (p / 0.65f).coerceIn(0.18f, 1f)
  val tipY = groundY - (h * 0.46f * stemGrowth)
  val tipX = cx + breeze

  val stemPath =
    Path().apply {
      moveTo(cx, groundY)
      quadraticTo(cx - breeze * 0.4f, (groundY + tipY) * 0.55f, tipX, tipY)
    }
  drawPath(
    path = stemPath,
    color = palette.leafDeep,
    style = Stroke(width = (2.6f + 1.4f * stemGrowth).dp.toPx(), cap = StrokeCap.Round),
  )

  val leafProg = ((p - 0.05f) / 0.45f).coerceIn(0f, 1f)
  if (leafProg > 0f) {
    val midY = groundY - (groundY - tipY) * 0.45f
    val midX = (cx + tipX) * 0.5f
    drawLeaf(
      anchor = Offset(midX, midY),
      angleDeg = -135f + sway * 4f,
      length = (16f * leafProg) * (w / 100f),
      width = (7f * leafProg) * (w / 100f),
      color = palette.leafMid,
    )
    if (p >= 0.16f) {
      drawLeaf(
        anchor = Offset(midX, midY - 4.dp.toPx()),
        angleDeg = -42f + sway * 4f,
        length = (17f * leafProg) * (w / 100f),
        width = (7.2f * leafProg) * (w / 100f),
        color = palette.leafLight,
      )
    }
  }

  val budProg = ((p - 0.25f) / 0.35f).coerceIn(0f, 1f)
  val bloomProg = ((p - 0.52f) / 0.48f).coerceIn(0f, 1f)
  val headCenter = Offset(tipX, tipY)

  if (bloomProg <= 0.05f) {
    val budR = (4.dp.toPx() + 5.dp.toPx() * budProg)
    drawCircle(color = palette.blossom.copy(alpha = 0.85f), radius = budR, center = headCenter)
    drawLeaf(anchor = Offset(tipX, tipY + budR * 0.4f), angleDeg = -115f, length = budR * 1.6f, width = budR * 0.6f, color = palette.leafDeep)
    drawLeaf(anchor = Offset(tipX, tipY + budR * 0.4f), angleDeg = -65f, length = budR * 1.6f, width = budR * 0.6f, color = palette.leafMid)
  } else {
    val petalLen = (11f + 12f * bloomProg) * (w / 100f)
    val petalWidth = (6f + 6.5f * bloomProg) * (w / 100f)
    val petalCount = if (p >= 0.80f) 6 else 5
    val spinOffset = if (p >= 0.995f) sin(shimmer) * 5f else 0f

    for (i in 0 until petalCount) {
      val deg = (i * (360f / petalCount)) + spinOffset - 90f
      drawPetal(center = headCenter, angleDeg = deg, length = petalLen, width = petalWidth, color = palette.blossom)
    }
    if (bloomProg > 0.45f) {
      val innerFactor = ((bloomProg - 0.45f) / 0.55f).coerceIn(0f, 1f)
      for (i in 0 until petalCount) {
        val deg = (i * (360f / petalCount)) + (180f / petalCount) + spinOffset - 90f
        drawPetal(
          center = headCenter,
          angleDeg = deg,
          length = petalLen * 0.68f * innerFactor,
          width = petalWidth * 0.65f * innerFactor,
          color = palette.highlight.copy(alpha = 0.92f),
        )
      }
    }
    val coreR = (4.5f + 3.5f * bloomProg) * (w / 100f)
    drawCircle(color = Color(0xFFF3BA4A), radius = coreR, center = headCenter)
    drawCircle(color = Color(0xFFFFF2B5), radius = coreR * 0.52f, center = Offset(headCenter.x - coreR * 0.18f, headCenter.y - coreR * 0.18f))
  }
}

internal fun DrawScope.drawCactusBloomPlant(
  cx: Float,
  groundY: Float,
  w: Float,
  h: Float,
  p: Float,
  breeze: Float,
  palette: PlantPalette,
) {
  val bodyGrow = (p / 0.60f).coerceIn(0.28f, 1f)
  val colW = (13f + 5f * bodyGrow) * (w / 100f)
  val colH = h * 0.38f * bodyGrow
  val topX = cx + breeze * 0.2f
  val topY = groundY - colH

  // Main ribbed cactus column
  drawRoundRect(
    color = palette.leafMid,
    topLeft = Offset(topX - colW * 0.5f, topY),
    size = Size(colW, colH + 3.dp.toPx()),
    cornerRadius = CornerRadius(colW * 0.5f, colW * 0.5f),
  )
  drawRoundRect(
    color = palette.leafLight.copy(alpha = 0.55f),
    topLeft = Offset(topX - colW * 0.2f, topY + 3.dp.toPx()),
    size = Size(colW * 0.4f, (colH - 4.dp.toPx()).coerceAtLeast(4f)),
    cornerRadius = CornerRadius(colW * 0.2f, colW * 0.2f),
  )

  // Side cactus arm sprouting after 26%
  if (p >= 0.26f) {
    val armProg = ((p - 0.26f) / 0.34f).coerceIn(0.2f, 1f)
    val armStartY = groundY - colH * 0.45f
    val armPath =
      Path().apply {
        moveTo(topX + colW * 0.35f, armStartY)
        quadraticTo(
          topX + colW * (0.95f + 0.35f * armProg),
          armStartY,
          topX + colW * (0.92f + 0.3f * armProg),
          armStartY - colH * 0.35f * armProg,
        )
      }
    drawPath(
      path = armPath,
      color = palette.leafDeep,
      style = Stroke(width = colW * 0.52f, cap = StrokeCap.Round),
    )
  }

  // Crown desert bloom at top of cactus (50% -> 100%)
  val bloomProg = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
  if (bloomProg > 0f) {
    val flowerCenter = Offset(topX, topY - 1.dp.toPx())
    val crownPetalLen = (8.5f + 9f * bloomProg) * (w / 100f)
    val crownPetalW = (4.8f + 3.5f * bloomProg) * (w / 100f)
    val cactusBloom = lerp(Color(0xFFF46D8A), palette.blossom, 0.50f)
    listOf(-130f, -108f, -90f, -72f, -50f).forEachIndexed { idx, deg ->
      drawPetal(
        center = flowerCenter,
        angleDeg = deg,
        length = crownPetalLen * (if (idx == 2) 1.05f else 0.90f),
        width = crownPetalW,
        color = if (idx % 2 == 0) cactusBloom else palette.highlight,
      )
    }
    drawCircle(
      color = Color(0xFFF7C948),
      radius = (3.2f + 2.0f * bloomProg) * (w / 100f),
      center = Offset(flowerCenter.x, flowerCenter.y - crownPetalLen * 0.26f),
    )
  }
}

internal fun DrawScope.drawLeaf(
  anchor: Offset,
  angleDeg: Float,
  length: Float,
  width: Float,
  color: Color,
) {
  val rad = angleDeg * (PI / 180.0)
  val cosA = cos(rad).toFloat()
  val sinA = sin(rad).toFloat()
  fun pt(lx: Float, ly: Float) = Offset(anchor.x + lx * cosA - ly * sinA, anchor.y + lx * sinA + ly * cosA)

  val start = anchor
  val top = pt(length * 0.52f, -width * 0.55f)
  val tip = pt(length, 0f)
  val bottom = pt(length * 0.52f, width * 0.55f)
  val path =
    Path().apply {
      moveTo(start.x, start.y)
      quadraticTo(top.x, top.y, tip.x, tip.y)
      quadraticTo(bottom.x, bottom.y, start.x, start.y)
      close()
    }
  drawPath(path = path, color = color)
}

internal fun DrawScope.drawPetal(
  center: Offset,
  angleDeg: Float,
  length: Float,
  width: Float,
  color: Color,
) {
  val rad = angleDeg * (PI / 180.0)
  val cosA = cos(rad).toFloat()
  val sinA = sin(rad).toFloat()
  fun pt(lx: Float, ly: Float) = Offset(center.x + lx * cosA - ly * sinA, center.y + lx * sinA + ly * cosA)

  val base = pt(length * 0.12f, 0f)
  val sideA = pt(length * 0.72f, -width * 0.60f)
  val tip = pt(length, 0f)
  val sideB = pt(length * 0.72f, width * 0.60f)
  val path =
    Path().apply {
      moveTo(base.x, base.y)
      quadraticTo(sideA.x, sideA.y, tip.x, tip.y)
      quadraticTo(sideB.x, sideB.y, base.x, base.y)
      close()
    }
  drawPath(path = path, color = color)
}

internal fun DrawScope.drawMiniBlossom(
  center: Offset,
  radius: Float,
  petalColor: Color,
  centerColor: Color,
  openFactor: Float,
) {
  if (openFactor < 0.35f) {
    drawCircle(color = petalColor, radius = radius * 0.72f, center = center)
  } else {
    val pDist = radius * 0.55f * openFactor
    val pR = radius * 0.48f
    for (i in 0 until 5) {
      val a = (i * 72.0 - 90.0) * (PI / 180.0)
      drawCircle(
        color = petalColor,
        radius = pR,
        center = Offset(center.x + (cos(a) * pDist).toFloat(), center.y + (sin(a) * pDist).toFloat()),
      )
    }
    drawCircle(color = centerColor, radius = radius * 0.32f, center = center)
  }
}
