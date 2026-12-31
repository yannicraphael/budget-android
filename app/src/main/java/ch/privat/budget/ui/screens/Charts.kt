@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.heightIn
import ch.privat.budget.util.tr
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.theme.Gold
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Money
import java.time.YearMonth
import kotlin.math.max

/** Ruhige Farbpalette für Kategorien, im dunklen Modus aufgehellt */
@Composable
fun chartPalette(): List<Color> = if (ch.privat.budget.ui.theme.LocalDarkTheme.current) {
    listOf(Color(0xFFB9C6E4), Gold, Color(0xFF7FA6C9), Color(0xFFE3CF8E), Color(0xFF8E9BB5), Color(0xFF6E8CB0), Color(0xFF5A6478))
} else {
    listOf(Color(0xFF14213D), Gold, Color(0xFF4C6A92), Color(0xFFB08D57), Color(0xFF8FA9C9), Color(0xFF2B3A5C), Color(0xFFC9D0DC))
}

/**
 * Eine Kategorie ([id], [icon]) oder ein Geschäft in der Auswertung; [sub] steht klein unter dem Balken, [shop] leer = ohne Bezeichnung,
 * [part] = Teil der Buchungen ([BookingsPart]) statt einer Kategorie. [amount] unter 0: es kam mehr zurück, als ausgegeben wurde.
 */
class RankItem(val id: Long?, val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector?, val amount: Long, val sub: String? = null, val shop: String? = null, val part: String? = null)

private const val RANKING_VISIBLE = 10

/** Ausgaben als Rangliste: der Balken vergleicht mit dem grössten Eintrag, Entlastendes steht ohne Balken am Schluss. Lange Listen zeigen zuerst die 10 grössten. */
@Composable
fun ExpenseRanking(items: List<RankItem>, onOpen: (RankItem) -> Unit) {
    val sorted = items.filter { it.amount != 0L }.sortedByDescending { it.amount }
    var showAll by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val biggest = sorted.firstOrNull()?.amount ?: 1L
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        (if (showAll) sorted else sorted.take(RANKING_VISIBLE)).forEachIndexed { i, c ->
            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(c) }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (c.icon != null) CategoryIconBox(c.icon, selected = false)
                Column(Modifier.weight(1f).padding(start = if (c.icon != null) 12.dp else 0.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(c.name, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(ch.privat.budget.ui.money(c.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 8.dp))
                    }
                    if (c.amount > 0) Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                        Box(Modifier.fillMaxWidth((c.amount.toFloat() / biggest).coerceIn(0.02f, 1f)).height(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    }
                    if (c.sub != null) Text(c.sub, style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.padding(top = 4.dp))
                }
                Icon(
                    ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null,
                    tint = muted, modifier = Modifier.padding(start = 10.dp).size(14.dp),
                )
            }
        }
        if (sorted.size > RANKING_VISIBLE) {
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                if (showAll) tr("Weniger anzeigen") else tr("Alle {0} anzeigen", sorted.size),
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().clickable { showAll = !showAll }.padding(16.dp),
            )
        }
    }
}

data class MonthBar(val month: YearMonth, val income: Long, val expenses: Long) {
    val saved: Long get() = income - expenses
}

/** Säulen: Einnahmen und Ausgaben je Monat, mit Betragslinien. Antippen zeigt die Zahlen des Monats. */
@Composable
fun MonthBars(bars: List<MonthBar>, start: YearMonth? = null, current: YearMonth? = null, onOpen: (YearMonth, String) -> Unit = { _, _ -> }) {
    if (bars.isEmpty()) return
    val incomeColor = chartPalette()[0]
    val expenseColor = chartPalette()[2]
    val grid = MaterialTheme.colorScheme.outlineVariant
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val strong = MaterialTheme.colorScheme.onSurface
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = muted)
    var selected by remember(bars.size, start) { mutableIntStateOf(bars.indexOfFirst { it.month == start }.takeIf { it >= 0 } ?: bars.lastIndex) }
    val maxV = max(1L, bars.maxOf { max(it.income, it.expenses) })

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        val sel = bars[selected.coerceIn(0, bars.lastIndex)]
        Text(Dates.month(sel.month), style = MaterialTheme.typography.titleMedium)
        // Antippen zeigt die Buchungen des gewählten Monats
        androidx.compose.foundation.layout.FlowRow(Modifier.padding(top = 4.dp, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Legend(incomeColor, tr("Einnahmen {0}", ch.privat.budget.ui.money(sel.income, withCurrency = false))) { onOpen(sel.month, BookingsPart.INCOME) }
            Legend(expenseColor, tr("Ausgaben {0}", ch.privat.budget.ui.money(sel.expenses, withCurrency = false))) { onOpen(sel.month, BookingsPart.EXPENSE) }
        }
        Text(
            if (sel.month == current) tr("Bisher gespart {0}", ch.privat.budget.ui.money(sel.saved)) else tr("Gespart {0}", ch.privat.budget.ui.money(sel.saved)),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (sel.saved >= 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(12.dp))
        val barsText = tr("Einnahmen und Ausgaben der letzten Monate. {0}: Einnahmen {1}, Ausgaben {2}", Dates.month(sel.month), ch.privat.budget.ui.money(sel.income, withCurrency = false), ch.privat.budget.ui.money(sel.expenses, withCurrency = false))
        val step = niceStep(maxV / 3)
        val top = Math.floorDiv(maxV + step - 1, step) * step
        val steps = (0..(top / step).toInt()).map { it * step }
        val axis = steps.map { measurer.measure(Money.formatWhole(it, withCurrency = false), labelStyle) }
        val gutter = with(LocalDensity.current) { if (hide) 0f else axis.maxOf { it.size.width } + 8.dp.toPx() }
        Canvas(
            Modifier.fillMaxWidth().height(180.dp).semantics { contentDescription = barsText }.pointerInput(bars.size, gutter) {
                detectTapGestures { o -> selected = ((o.x - gutter) / ((size.width - gutter) / bars.size)).toInt().coerceIn(0, bars.lastIndex) }
            }
        ) {
            val bottom = size.height - 20.dp.toPx() // Platz für die Monatsnamen
            val head = 8.dp.toPx() // halbe Höhe der obersten Beschriftung
            fun y(v: Long) = bottom - (bottom - head) * v.coerceAtLeast(0) / top
            steps.forEachIndexed { i, v ->
                drawLine(grid, Offset(gutter, y(v)), Offset(size.width, y(v)), if (v == 0L) 1.dp.toPx() else 0.5.dp.toPx())
                if (!hide) drawText(axis[i], topLeft = Offset(gutter - 8.dp.toPx() - axis[i].size.width, y(v) - axis[i].size.height / 2f))
            }
            val slot = (size.width - gutter) / bars.size
            val barW = minOf(slot * 0.32f, 14.dp.toPx())
            val names = bars.mapIndexed { i, b ->
                measurer.measure(Dates.month(b.month).take(3), if (i == selected) labelStyle.copy(color = strong, fontWeight = FontWeight.SemiBold) else labelStyle)
            }
            // Bei grosser Schrift haben nicht alle Namen Platz: dann jeder zweite, der gewählte Monat immer
            val every = if (names.maxOf { it.size.width } + 2.dp.toPx() <= slot) 1 else 2
            bars.forEachIndexed { i, b ->
                val x = gutter + i * slot + slot / 2
                val alpha = if (i == selected) 1f else 0.45f
                drawRect(incomeColor.copy(alpha = alpha), Offset(x - barW - 1f, y(b.income)), Size(barW, bottom - y(b.income)))
                drawRect(expenseColor.copy(alpha = alpha), Offset(x + 1f, y(b.expenses)), Size(barW, bottom - y(b.expenses)))
                val show = if (every == 1) true else i == selected || ((i - selected) % 2 == 0)
                if (show) drawText(names[i], topLeft = Offset((x - names[i].size.width / 2f).coerceIn(0f, size.width - names[i].size.width), bottom + 5.dp.toPx()))
            }
        }
    }
}

/** Linie: Gesamtvermögen pro Monat. Antippen oder waagrecht Wischen zeigt den Stand eines Monats, wie in der Sparprojektion. */
@Composable
fun NetWorthLine(points: List<Pair<YearMonth, Long>>, priceDays: Map<YearMonth, java.time.LocalDate> = emptyMap()) {
    val line = chartPalette()[0]
    val grid = MaterialTheme.colorScheme.outlineVariant
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surface
    val hide = ch.privat.budget.ui.LocalHideAmounts.current
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = muted)
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        if (points.size < 2) {
            Text(
                if (points.isEmpty()) tr("Kurve ab dem ersten Bitcoin-Kurs")
                else tr("Gesamtvermögen {0}: {1}. Kurve ab nächstem Monat.", Dates.month(points[0].first), ch.privat.budget.ui.money(points[0].second)),
                style = MaterialTheme.typography.bodyMedium,
                color = muted,
            )
            return@Column
        }
        var selected by remember(points.size) { mutableIntStateOf(points.lastIndex) }
        val i0 = selected.coerceIn(0, points.lastIndex)
        val (month, value) = points[i0]
        val diff = value - points.first().second
        Text(if (i0 == points.lastIndex) Dates.month(month) else tr("Ende {0}", Dates.month(month)), style = MaterialTheme.typography.bodySmall, color = muted)
        Text(ch.privat.budget.ui.money(value), style = MaterialTheme.typography.titleLarge)
        if (i0 > 0) Text(
            tr("{0}{1} seit {2}", if (diff >= 0) "+" else "", ch.privat.budget.ui.money(diff), Dates.month(points.first().first)),
            style = MaterialTheme.typography.bodySmall,
            color = if (diff >= 0) ch.privat.budget.ui.theme.Positive else MaterialTheme.colorScheme.error,
        ) else Text(tr("Beginn der Kurve"), style = MaterialTheme.typography.bodySmall, color = muted)
        priceDays[month]?.let { Text(tr("Bitcoin-Kurs vom {0}", Dates.dayMonth(it)), style = MaterialTheme.typography.bodySmall, color = muted) }
        Spacer(Modifier.height(12.dp))
        // Abstand nach der Zeit: fehlt ein Monat, bleibt die Lücke sichtbar (FM-27Q1-111)
        val at = points.map { java.time.temporal.ChronoUnit.MONTHS.between(points.first().first, it.first).toInt() }
        val span = at.last().coerceAtLeast(1)
        val lo = points.minOf { it.second }
        val hi = points.maxOf { it.second }
        val step = niceStep(((hi - lo) / 3).coerceAtLeast(1))
        val minV = Math.floorDiv(lo, step) * step
        val maxV = maxOf(Math.floorDiv(hi + step - 1, step) * step, minV + step)
        val lineText = tr("Verlauf des Gesamtvermögens. {0}: {1}", Dates.month(month), ch.privat.budget.ui.money(value))
        val steps = generateSequence(minV) { it + step }.takeWhile { it <= maxV }.toList()
        val axis = steps.map { measurer.measure(Money.formatWhole(it, withCurrency = false), labelStyle) }
        val density = LocalDensity.current
        val gutter = with(density) { if (hide) 0f else axis.maxOf { it.size.width } + 8.dp.toPx() }
        val right = with(density) { 6.dp.toPx() } // Platz für den Punkt des letzten Monats
        fun pick(x: Float, width: Float) {
            val m = (x - gutter) / ((width - gutter - right) / span)
            val i = at.indices.minBy { kotlin.math.abs(at[it] - m) }
            if (i != selected) selected = i
        }
        Canvas(
            Modifier.fillMaxWidth().height(160.dp).semantics { contentDescription = lineText }
                .pointerInput(points.size, gutter) { detectTapGestures { o -> pick(o.x, size.width.toFloat()) } }
                .pointerInput(points.size, gutter) { detectHorizontalDragGestures { change, _ -> pick(change.position.x, size.width.toFloat()) } }
        ) {
            val stepX = (size.width - gutter - right) / span
            val head = 8.dp.toPx() // halbe Höhe der obersten Beschriftung
            val foot = 8.dp.toPx()
            fun y(v: Long) = size.height - foot - (size.height - head - foot) * (v - minV) / (maxV - minV)
            steps.forEachIndexed { i, v ->
                drawLine(grid, Offset(gutter, y(v)), Offset(size.width, y(v)), 0.5.dp.toPx())
                if (!hide) drawText(axis[i], topLeft = Offset(gutter - 8.dp.toPx() - axis[i].size.width, y(v) - axis[i].size.height / 2f))
            }
            val path = Path()
            points.forEachIndexed { i, (_, v) ->
                val p = Offset(gutter + at[i] * stepX, y(v))
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            drawPath(path, line, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            val sx = gutter + at[i0] * stepX
            drawLine(line.copy(alpha = 0.35f), Offset(sx, 0f), Offset(sx, size.height), 1.dp.toPx())
            drawCircle(surface, 6.dp.toPx(), Offset(sx, y(value)))
            drawCircle(line, 4.5.dp.toPx(), Offset(sx, y(value)))
        }
        Row(Modifier.fillMaxWidth().padding(start = with(density) { gutter.toDp() }, top = 6.dp)) {
            Text(Dates.month(points.first().first), style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f))
            Text(Dates.month(points.last().first), style = MaterialTheme.typography.bodySmall, color = muted)
        }
    }
}

@Composable
private fun Legend(color: Color, text: String, onClick: () -> Unit) {
    Row(Modifier.clickable(onClick = onClick).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
        Icon(ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp).size(12.dp))
    }
}
