package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.luminance
import com.example.data.model.toPastelColorKey
import com.example.data.model.toSwatch
import com.example.domain.CategorySpendSlice
import com.example.domain.CurrencyFormatter
import com.example.domain.DailySpendPoint
import com.example.domain.PeriodCashflowBar
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun GhibliDonutChart(
  slices: List<CategorySpendSlice>,
  totalExpenseCentavos: Long,
  selectedIndex: Int?,
  onSelectSlice: (Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val animatedSweepFactor by
    animateFloatAsState(
      targetValue = if (slices.isEmpty()) 0f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "donut_sweep",
    )

  val selectedSlice = selectedIndex?.let { slices.getOrNull(it) }
  val centerLabel = selectedSlice?.categoryName ?: "Total Spent"
  val centerAmount = selectedSlice?.amountCentavos ?: totalExpenseCentavos
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Box(modifier = modifier.size(220.dp), contentAlignment = Alignment.Center) {
    Canvas(
      modifier =
        Modifier.size(220.dp).pointerInput(slices) {
          detectTapGestures { offset ->
            if (slices.isEmpty() || totalExpenseCentavos <= 0L) return@detectTapGestures
            val cx = size.width / 2f
            val cy = size.height / 2f
            val dx = offset.x - cx
            val dy = offset.y - cy
            val dist = hypot(dx, dy)
            val outerR = size.width / 2f
            val innerR = outerR * 0.48f
            if (dist < innerR || dist > outerR) {
              onSelectSlice(null)
              return@detectTapGestures
            }
            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
            if (angle < 0f) angle += 360f
            var running = 0f
            var hit: Int? = null
            slices.forEachIndexed { idx, slice ->
              val sweep = (slice.amountCentavos.toFloat() / totalExpenseCentavos.toFloat()) * 360f
              if (angle in running..(running + sweep)) {
                hit = if (selectedIndex == idx) null else idx
                return@forEachIndexed
              }
              running += sweep
            }
            onSelectSlice(hit)
          }
        }
    ) {
      val baseStroke = 32.dp.toPx()
      if (slices.isEmpty() || totalExpenseCentavos <= 0L) {
        drawArc(
          color = trackColor,
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = Offset(baseStroke / 2f, baseStroke / 2f),
          size = Size(size.width - baseStroke, size.height - baseStroke),
          style = Stroke(width = baseStroke),
        )
        return@Canvas
      }

      var startAngle = -90f
      val gapDegrees = if (slices.size > 1) 2.5f else 0f
      slices.forEachIndexed { index, slice ->
        val rawSweep =
          (slice.amountCentavos.toFloat() / totalExpenseCentavos.toFloat()) * 360f * animatedSweepFactor
        val sweep = (rawSweep - gapDegrees).coerceAtLeast(1.5f)
        val isSelected = selectedIndex == index
        val strokeWidth = if (isSelected) baseStroke + 8.dp.toPx() else baseStroke
        val inset = strokeWidth / 2f + 4.dp.toPx()
        val color = slice.pastelColorKey.toPastelColorKey().toSwatch().chartFill
        val alpha = if (selectedIndex == null || isSelected) 1f else 0.45f

        drawArc(
          color = color.copy(alpha = alpha),
          startAngle = startAngle + gapDegrees / 2f,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = Size(size.width - inset * 2f, size.height - inset * 2f),
          style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        startAngle += rawSweep
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 28.dp),
    ) {
      Text(
        text = centerLabel,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
      Text(
        text = CurrencyFormatter.formatPeso(centerAmount),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      if (selectedSlice != null) {
        Text(
          text = "${selectedSlice.sharePercent.toInt()}% • ${selectedSlice.transactionCount} tx",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun GhibliDailyRhythmChart(
  points: List<DailySpendPoint>,
  calmDaysCount: Int,
  modifier: Modifier = Modifier,
) {
  val isNight = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val todayColor = MaterialTheme.colorScheme.primary
  val pastDayColor =
    if (isNight) Color(0xFF7FA98B).copy(alpha = 0.78f)
    else Color(0xFF8BB896)
  val calmDotColor =
    if (isNight) Color(0xFF9AC5A0) else Color(0xFF5D9969)
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  val maxCentavos =
    points.maxOfOrNull { it.expenseCentavos }?.coerceAtLeast(100_00L) ?: 100_00L
  val todayExpense = points.firstOrNull { it.isToday }?.expenseCentavos ?: 0L

  val animProgress by
    animateFloatAsState(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "daily_rhythm_anim",
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "This Week's Rhythm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (todayExpense == 0L) "Today is calm so far"
              else "Today: ${CurrencyFormatter.formatPesoCompact(todayExpense)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "$calmDaysCount calm day${if (calmDaysCount == 1) "" else "s"}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Canvas(modifier = Modifier.fillMaxWidth().height(112.dp)) {
        val count = points.size.coerceAtLeast(1)
        val slotWidth = size.width / count
        val barWidth = (slotWidth * 0.42f).coerceAtMost(22.dp.toPx())

        drawLine(
          color = gridColor.copy(alpha = 0.55f),
          start = Offset(0f, size.height * 0.5f),
          end = Offset(size.width, size.height * 0.5f),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = gridColor,
          start = Offset(0f, size.height - 1.dp.toPx()),
          end = Offset(size.width, size.height - 1.dp.toPx()),
          strokeWidth = 1.dp.toPx(),
        )

        points.forEachIndexed { idx, pt ->
          val cx = slotWidth * idx + slotWidth / 2f
          if (pt.expenseCentavos <= 0L) {
            drawCircle(
              color = calmDotColor.copy(alpha = 0.72f),
              radius = 3.5.dp.toPx(),
              center = Offset(cx, size.height - 7.dp.toPx()),
            )
          } else {
            val ratio = (pt.expenseCentavos.toFloat() / maxCentavos.toFloat()).coerceIn(0f, 1f)
            val barH = (size.height * 0.88f * ratio * animProgress).coerceAtLeast(6.dp.toPx())
            drawRoundRect(
              color = if (pt.isToday) todayColor else pastDayColor,
              topLeft = Offset(cx - barWidth / 2f, size.height - barH),
              size = Size(barWidth, barH),
              cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        points.forEach { pt ->
          Text(
            text = if (pt.isToday) "Today" else pt.dayLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (pt.isToday) FontWeight.Bold else FontWeight.Normal,
            color =
              if (pt.isToday) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun GhibliCashflowBarChart(
  bars: List<PeriodCashflowBar>,
  modifier: Modifier = Modifier,
) {
  val isNight = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val incomeColor = if (isNight) Color(0xFF8CC597) else Color(0xFF6DA679)
  val expenseColor = if (isNight) Color(0xFFE699A0) else Color(0xFFD98790)
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val maxCentavos =
    bars.maxOfOrNull { maxOf(it.incomeCentavos, it.expenseCentavos) }?.coerceAtLeast(100_00L)
      ?: 100_00L

  val animProgress by
    animateFloatAsState(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "bar_anim",
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "6-Month Cashflow Rhythm",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          LegendDot(color = incomeColor, label = "In")
          LegendDot(color = expenseColor, label = "Out")
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
        val count = bars.size.coerceAtLeast(1)
        val groupWidth = size.width / count
        val barWidth = (groupWidth * 0.28f).coerceAtMost(18.dp.toPx())
        val gap = 4.dp.toPx()

        for (i in 0..2) {
          val y = size.height * (i / 2f)
          drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        bars.forEachIndexed { idx, bar ->
          val centerX = groupWidth * idx + groupWidth / 2f
          val incRatio = (bar.incomeCentavos.toFloat() / maxCentavos.toFloat()).coerceIn(0f, 1f)
          val expRatio = (bar.expenseCentavos.toFloat() / maxCentavos.toFloat()).coerceIn(0f, 1f)

          val incHeight = (size.height * incRatio * animProgress).coerceAtLeast(if (bar.incomeCentavos > 0) 4.dp.toPx() else 0f)
          val expHeight = (size.height * expRatio * animProgress).coerceAtLeast(if (bar.expenseCentavos > 0) 4.dp.toPx() else 0f)

          val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
          if (incHeight > 0f) {
            drawRoundRect(
              color = incomeColor,
              topLeft = Offset(centerX - barWidth - gap / 2f, size.height - incHeight),
              size = Size(barWidth, incHeight),
              cornerRadius = corner,
            )
          }
          if (expHeight > 0f) {
            drawRoundRect(
              color = expenseColor,
              topLeft = Offset(centerX + gap / 2f, size.height - expHeight),
              size = Size(barWidth, expHeight),
              cornerRadius = corner,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        bars.forEach { bar ->
          Text(
            text = bar.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Peak scale: ${CurrencyFormatter.formatPesoCompact(maxCentavos)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
