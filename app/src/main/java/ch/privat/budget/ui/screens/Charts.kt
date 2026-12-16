@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.YearMonth
import kotlin.math.max
import kotlin.math.roundToInt

/** Ruhige Farbpalette für Kategorien, im dunklen Modus aufgehellt */
@Composable
fun chartPalette(): List<Color> = if (ch.privat.budget.ui.theme.LocalDarkTheme.current) {
    listOf(Color(0xFFB9C6E4), Gold, Color(0xFF7FA6C9), Color(0xFFE3CF8E), Color(0xFF8E9BB5), Color(0xFF6E8CB0), Color(0xFF5A6478))
} else {
    listOf(Color(0xFF14213D), Gold, Color(0xFF4C6A92), Color(0xFFB08D57), Color(0xFF8FA9C9), Color(0xFF2B3A5C), Color(0xFFC9D0DC))
}

/** Ring: Ausgaben nach Kategorie. Die grössten 6 einzeln, der Rest als "Übrige". */
@Composable
fun ExpenseDonut(items: List<Pair<String, Long>>) {
    val palette = chartPalette()
    val sorted = items.filter { it.second > 0 }.sortedByDescending { it.second }
    val shown = if (sorted.size > 7) sorted.take(6) + ("Übrige" to sorted.drop(6).sumOf { it.second }) else sorted
    val total = shown.sumOf { it.second }.coerceAtLeast(1)
    val track = MaterialTheme.colorScheme.surfaceVariant

    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
            val donutParts = mutableListOf<String>()
            for ((n, v) in shown) donutParts.add(n + " " + ch.privat.budget.ui.money(v, withCurrency = false))
            val donutText = "Ausgaben nach Kategorie: " + donutParts.joinToString(", ")
            Canvas(Modifier.size(180.dp).semantics { contentDescription = donutText }) {
                val stroke = 28.dp.toPx()
                val d = size.minDimension - stroke
                val topLeft = Offset((size.width - d) / 2, (size.height - d) / 2)
                drawArc(track, 0f, 360f, false, topLeft, Size(d, d), style = Stroke(stroke))
                var start = -90f
                shown.forEachIndexed { i, (_, v) ->
                    val sweep = 360f * v / total
                    drawArc(palette[i % palette.size], start, (sweep - 1.5f).coerceAtLeast(0.5f), false, topLeft, Size(d, d), style = Stroke(stroke, cap = StrokeCap.Butt))
                    start += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ausgaben", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(ch.privat.budget.ui.money(total, withCurrency = false), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(16.dp))
        shown.forEachIndexed { i, (name, v) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(palette[i % palette.size], CircleShape))
                Spacer(Modifier.width(10.dp))
                Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("${(v * 100.0 / total).roundToInt()} %", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(ch.privat.budget.ui.money(v, withCurrency = false), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
            }
        }
    }
}

data class MonthBar(val month: YearMonth, val income: Long, val expenses: Long) {
    val saved: Long get() = income - expenses
}

/** Säulen: Einnahmen und Ausgaben je Monat. Antippen zeigt die Zahlen des Monats. */
@Composable
fun MonthBars(bars: List<MonthBar>) {
    if (bars.isEmpty()) return
    val incomeColor = chartPalette()[0]
    val expenseColor = Gold
    val grid = MaterialTheme.colorScheme.outlineVariant
    var selected by remember(bars.size) { mutableIntStateOf(bars.lastIndex) }
    val maxV = max(1L, bars.maxOf { max(it.income, it.expenses) })

    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        val sel = bars[selected.coerceIn(0, bars.lastIndex)]
        Text(Dates.month(sel.month), style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.FlowRow(Modifier.padding(top = 4.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Legend(incomeColor, "Einnahmen " + ch.privat.budget.ui.money(sel.income, withCurrency = false))
            Legend(expenseColor, "Ausgaben " + ch.privat.budget.ui.money(sel.expenses, withCurrency = false))
        }
        Text(
            "Gespart " + ch.privat.budget.ui.money(sel.saved),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (sel.saved >= 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(12.dp))
        val barsText = "Einnahmen und Ausgaben der letzten Monate. " + Dates.month(sel.month) + ": Einnahmen " + ch.privat.budget.ui.money(sel.income, withCurrency = false) +
            ", Ausgaben " + ch.privat.budget.ui.money(sel.expenses, withCurrency = false)
        Canvas(
            Modifier.fillMaxWidth().height(160.dp).semantics { contentDescription = barsText }.pointerInput(bars.size) {
                detectTapGestures { o -> selected = (o.x / (size.width / bars.size)).toInt().coerceIn(0, bars.lastIndex) }
            }
        ) {
            val slot = size.width / bars.size
            val barW = minOf(slot * 0.32f, 14.dp.toPx())
            drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            bars.forEachIndexed { i, b ->
                val x = i * slot + slot / 2
                val alpha = if (i == selected) 1f else 0.45f
                val hi = size.height * b.income / maxV
                val he = size.height * b.expenses / maxV
                drawRect(incomeColor.copy(alpha = alpha), Offset(x - barW - 1f, size.height - hi), Size(barW, hi))
                drawRect(expenseColor.copy(alpha = alpha), Offset(x + 1f, size.height - he), Size(barW, he))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            bars.forEachIndexed { i, b ->
                Text(
                    Dates.month(b.month).take(1),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (i == selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).clickable { selected = i },
                )
            }
        }
    }
}

/** Linie: Gesamtvermögen pro Monat */
@Composable
fun NetWorthLine(points: List<Pair<YearMonth, Long>>) {
    val line = chartPalette()[0]
    val grid = MaterialTheme.colorScheme.outlineVariant
    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        if (points.size < 2) {
            Text(
                if (points.isEmpty()) "Sobald die App einen Bitcoin-Kurs geladen hat, beginnt hier deine Vermögenskurve."
                else "Gesamtvermögen " + Dates.month(points[0].first) + ": " + ch.privat.budget.ui.money(points[0].second) +
                    ". Ab nächstem Monat siehst du hier die Entwicklung als Kurve.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        val last = points.last().second
        val first = points.first().second
        val diff = last - first
        Text(ch.privat.budget.ui.money(last), style = MaterialTheme.typography.titleLarge)
        Text(
            (if (diff >= 0) "+" else "") + ch.privat.budget.ui.money(diff) + " seit " + Dates.month(points.first().first),
            style = MaterialTheme.typography.bodySmall,
            color = if (diff >= 0) ch.privat.budget.ui.theme.Positive else MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(12.dp))
        val minV = points.minOf { it.second }
        val maxV = points.maxOf { it.second }
        val range = (maxV - minV).coerceAtLeast(1)
        val lineText = "Verlauf des Gesamtvermögens seit " + Dates.month(points.first().first) + ": von " + ch.privat.budget.ui.money(first, withCurrency = false) + " auf " + ch.privat.budget.ui.money(last, withCurrency = false)
        Canvas(Modifier.fillMaxWidth().height(140.dp).semantics { contentDescription = lineText }) {
            val stepX = size.width / (points.size - 1)
            fun y(v: Long) = size.height - (size.height * 0.9f * (v - minV) / range) - size.height * 0.05f
            drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            val path = Path()
            points.forEachIndexed { i, (_, v) ->
                val p = Offset(i * stepX, y(v))
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            drawPath(path, line, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Gold, 5.dp.toPx(), Offset((points.size - 1) * stepX, y(last)))
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text(Dates.month(points.first().first), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(Dates.month(points.last().first), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Legend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
    }
}
