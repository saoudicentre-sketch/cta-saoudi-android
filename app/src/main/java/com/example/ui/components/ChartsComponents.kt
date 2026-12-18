package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChartRangeMode
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.Worker
import com.example.data.model.computeMonthTotals
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Blue300
import com.example.ui.theme.Blue500
import com.example.ui.theme.Blue600
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.Emerald500
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.Red500
import com.example.ui.theme.Red700
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    containerColor: Color = PanelBg.copy(alpha = 0.90f),
    content: @Composable () -> Unit
) {
    val effectiveBorder = if (borderColor != null) {
        borderColor
    } else {
        val transition = rememberInfiniteTransition(label = "cardGlow")
        val animated by transition.animateColor(
            initialValue = Blue500.copy(alpha = 0.34f),
            targetValue = Red700.copy(alpha = 0.32f),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5500),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cardBorder"
        )
        animated
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, effectiveBorder),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        content()
    }
}

@Composable
fun TrendLineChartCard(
    months: Map<String, MonthFinance>,
    workers: List<Worker>,
    activeMonth: String,
    rangeMode: ChartRangeMode,
    fromMonth: String,
    toMonth: String,
    onRangeModeChange: (ChartRangeMode) -> Unit,
    onCustomRangeClick: () -> Unit,
    onQuickPrint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allKeys = (months.keys + activeMonth)
        .filter { it.matches(Regex("^\\d{4}-\\d{2}$")) }
        .distinct()
        .sorted()

    val keys = if (rangeMode == ChartRangeMode.CUSTOM) {
        allKeys.filter {
            (fromMonth.isBlank() || it >= fromMonth) && (toMonth.isBlank() || it <= toMonth)
        }.ifEmpty { listOf(activeMonth) }
    } else {
        val count = (rangeMode.monthsCount ?: 6).coerceAtLeast(1)
        allKeys.takeLast(count)
    }

    val totalsList = keys.map { key ->
        val m = months[key] ?: MonthFinance(key)
        key to computeMonthTotals(m, workers)
    }

    var rangeMenuOpen by remember { mutableStateOf(false) }

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "منحنى تطور المداخيل والمصاريف والصافي (DZD)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    Surface(
                        onClick = { rangeMenuOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        color = InputBg,
                        border = BorderStroke(1.dp, BorderInput),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rangeMode.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = rangeMenuOpen,
                        onDismissRequest = { rangeMenuOpen = false },
                        containerColor = PanelBg
                    ) {
                        ChartRangeMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.labelAr, color = TextPrimary) },
                                onClick = {
                                    rangeMenuOpen = false
                                    onRangeModeChange(mode)
                                    if (mode == ChartRangeMode.CUSTOM) onCustomRangeClick()
                                }
                            )
                        }
                    }
                }

                if (rangeMode == ChartRangeMode.CUSTOM) {
                    Surface(
                        onClick = onCustomRangeClick,
                        shape = RoundedCornerShape(10.dp),
                        color = InputBg,
                        border = BorderStroke(1.dp, BorderInput),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$fromMonth - $toMonth",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = Blue300
                            )
                        }
                    }
                }

                Text(
                    text = activeMonth,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Blue300
                )

                Surface(
                    onClick = onQuickPrint,
                    shape = RoundedCornerShape(10.dp),
                    color = Blue600.copy(alpha = 0.85f),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = "طباعة", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("طباعة", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(color = Emerald500, label = "المداخيل")
                LegendDot(color = Amber400, label = "المصاريف والرواتب")
                LegendDot(color = Blue500, label = "الصافي")
            }

            val maxV = totalsList.maxOfOrNull { (_, t) ->
                max(max(abs(t.monthIncome), abs(t.totalOutflows + t.totalSalaries)), abs(t.netCash))
            }?.coerceAtLeast(100.0) ?: 100.0
            val minV = totalsList.minOfOrNull { (_, t) -> min(0.0, t.netCash) } ?: 0.0
            val spanV = (maxV - minV).coerceAtLeast(1.0)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .padding(vertical = 6.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val padX = 24f
                    val padY = 16f
                    val drawW = (w - padX * 2).coerceAtLeast(1f)
                    val drawH = (h - padY * 2).coerceAtLeast(1f)

                    fun xAt(idx: Int): Float =
                        if (totalsList.size <= 1) padX + drawW / 2f
                        else padX + (drawW * idx / (totalsList.size - 1).toFloat())

                    fun yAt(v: Double): Float =
                        (h - padY - (((v - minV) / spanV) * drawH)).toFloat()

                    val zeroY = yAt(0.0)
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(padX, zeroY),
                        end = Offset(w - padX, zeroY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    fun drawSeries(values: List<Double>, color: Color) {
                        val path = Path()
                        values.forEachIndexed { idx, v ->
                            val x = xAt(idx)
                            val y = yAt(v)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        if (values.size > 1) {
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        values.forEachIndexed { idx, v ->
                            val pt = Offset(xAt(idx), yAt(v))
                            drawCircle(color = InputBg, radius = 8f, center = pt)
                            drawCircle(color = color, radius = 6f, center = pt)
                        }
                    }

                    drawSeries(totalsList.map { it.second.monthIncome }, Emerald500)
                    drawSeries(totalsList.map { it.second.totalOutflows + it.second.totalSalaries }, Amber500)
                    drawSeries(totalsList.map { it.second.netCash }, Blue500)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    totalsList.forEach { (key, _) ->
                        Text(
                            text = key,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = if (key == activeMonth) Blue300 else TextMuted,
                            fontWeight = if (key == activeMonth) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpensesDoughnutCard(
    totals: MonthTotals,
    modifier: Modifier = Modifier
) {
    val salPart = totals.totalSalaries
    val taxPart = totals.taxesOnly
    val finePart = totals.finesTotal
    val expPart = totals.dailyExpensesWithAdvances
    val donutSum = salPart + taxPart + finePart + expPart

    val rows = listOf(
        Triple("التسبيقات/الرواتب", salPart, Amber400),
        Triple("الضرائب والاشتراكات", taxPart, Blue500),
        Triple("الغرامات", finePart, Red500),
        Triple("المصاريف اليومية", expPart, Emerald500)
    )

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "توزيع مصاريف الشهر الحالي",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Icon(Icons.Rounded.DonutLarge, contentDescription = null, tint = Amber400)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rows.forEach { (label, value, color) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(
                                text = FormatUtils.formatCompact(value),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        val strokeW = 16.dp.toPx()
                        if (donutSum <= 0.0) {
                            drawArc(
                                color = BorderInput,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW)
                            )
                        } else {
                            var start = -90f
                            rows.forEach { (_, value, color) ->
                                val sweep = ((value / donutSum) * 360.0).toFloat()
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = color,
                                        startAngle = start,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = Stroke(width = strokeW)
                                    )
                                }
                                start += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الإجمالي", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = FormatUtils.formatCompact(donutSum),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaxesBarChartCard(
    totals: MonthTotals,
    modifier: Modifier = Modifier
) {
    val tx = totals.taxes
    val items = listOf(
        "IFU" to tx.ifu,
        "G50" to tx.g50,
        "Taxe" to tx.taxe,
        "TPF" to tx.tpf,
        "CNAS" to tx.cnas,
        "CASNOS" to tx.casnos,
        "IRG" to tx.irg,
        "PV & Vignettes" to tx.pvVignettes,
        "الغرامات" to tx.fines
    )
    val maxVal = items.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "مقارنة الضرائب والاشتراكات والغرامات (DZD)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = Emerald500)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { (label, value) ->
                    val pct = (value / maxVal).toFloat().coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier.width(86.dp),
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(InputBg)
                                .border(1.dp, BorderLine, RoundedCornerShape(99.dp))
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawRoundRect(
                                    color = Emerald500,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width * pct, size.height),
                                    cornerRadius = CornerRadius(99.dp.toPx(), 99.dp.toPx())
                                )
                            }
                        }
                        Text(
                            text = FormatUtils.formatCompact(value),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(66.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
