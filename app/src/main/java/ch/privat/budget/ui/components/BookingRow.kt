package ch.privat.budget.ui.components

import ch.privat.budget.util.own
import ch.privat.budget.util.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.privat.budget.data.Category
import ch.privat.budget.ui.CategoryIcons
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.LocalHideAmounts
import ch.privat.budget.ui.amountText
import ch.privat.budget.ui.screens.CategoryIconBox
import ch.privat.budget.ui.theme.Positive
import ch.privat.budget.util.Btc

/**
 * Eine Buchung in einer Liste (Audit 3, A2: dieselbe Zeile überall).
 * Symbol der Kategorie, Geschäft als Titel (sonst Kategorie), darunter Zusatz (Datum) · BTC-Menge · Was · Kategorie, rechts der Betrag.
 * Das Datum steht zuerst, damit ein langer Kategoriename es nicht abschneidet (Audit 6).
 */
@Composable
fun BookingRow(e: Entry, categories: List<Category>, extra: String? = null, markUpcoming: Boolean = false, showCategory: Boolean = true,
    /** Auf der Seite des Sparkontos oder von Bitpanda: dort ist ein Ausgang kein Übertrag, sondern geht weg */
    accountPage: Boolean = false, onClick: () -> Unit) {
    val hide = LocalHideAmounts.current
    val income = e.type == EntryType.INCOME || e.sale || e.incoming
    val btc = e.type == EntryType.BTC
    val atBitpanda = btc && e.signed == 0L
    val cat = e.categoryId?.let { id -> categories.firstOrNull { it.id == id } }
    val icon = when {
        btc -> CategoryIcons.of("bitcoin")!!
        // Übertrag Lohnkonto <-> Sparkonto (mit Bitpanda: dessen Logo, unten)
        e.type == EntryType.TRANSFER -> CategoryIcons.of("piggy") ?: CategoryIcons.forCategory("Sparen", null)
        else -> CategoryIcons.forCategory(cat?.name ?: e.title, cat?.icon)
    }
    // An wen oder von wem als Titel, wofür in der Zeile darunter (Yannic 25.12.2026, Einnahmen 28.12.2026)
    val (note, what) = if (e.type == EntryType.EXPENSE || e.type == EntryType.INCOME) ch.privat.budget.util.BookingName.run { title(e.note) to detail(e.note) } else ch.privat.budget.util.BookingName.shown(e.note.trim()) to ""
    val title = note.ifEmpty { own(e.title) }
    // Mit späterem Datum erfasst: zählt erst dann im Kontostand. Ohne Kategorie: die Zeile wäre zu lang (Audit 5)
    val upcoming = markUpcoming && e.date > java.time.LocalDate.now().toEpochDay()
    val repayment = e.linked > 0 && e.linked >= e.amount
    // Neben «von …» ist wenig Platz: das Datum dann kurz, sonst wird die Kategorie abgeschnitten (UM-27Q1-097)
    val shortDate = (e.type == EntryType.EXPENSE && -e.ownSigned != e.amount) && java.time.LocalDate.ofEpochDay(e.date).let { d ->
        extra == ch.privat.budget.util.Dates.relative(d) && d.year == java.time.LocalDate.now().year && d.isBefore(java.time.LocalDate.now().minusDays(1))
    }
    val sub = listOfNotNull(
        if (shortDate) java.time.LocalDate.ofEpochDay(e.date).format(ch.privat.budget.util.Lang.date("d.M.")) else extra,
        if (upcoming) tr("Vorerfasst") else null,
        if (btc) (if (hide) "•••• BTC" else (if (e.sale) "-" else "") + Btc.format(e.sats)) else null,
        what.ifEmpty { null },
        // Ganze Rückzahlung mit «Wofür»: ohne Kategorie, sonst steht der Name der Person doppelt. «Kaffee · Kaffee» nie.
        if (showCategory && note.isNotEmpty() && !upcoming && !(repayment && what.isNotEmpty()) && !own(e.title).equals(what, ignoreCase = true)) own(e.title) else null,
        // «Anteil» passt für die Miete wie für den Flug, «Rückzahlung» nicht (Yannic 28.12.2026)
        if (repayment) tr("Anteil") else null,
    ).joinToString(" · ")
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBox(if (e.type == EntryType.TRANSFER && e.bitpanda) ch.privat.budget.ui.AppIcons.BitpandaLogo else icon.vector, selected = false)
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        val small = MaterialTheme.typography.bodySmall
        // Geteilte Zahlung: der eigene Anteil gross, der bezahlte Betrag klein darunter (Yannic 23.12.2026)
        val shown = if (e.type == EntryType.EXPENSE) -e.ownSigned else e.amount
        // Der Betrag steht neben dem Titel, die zweite Zeile hat so die ganze Breite: Kategorien werden nicht mehr abgeschnitten (Yannic 28.12.2026)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(
                    // Kauf oder Verkauf ganz über Bitpanda: das Lohnkonto bewegt sich nicht (Yannic 31.12.2026)
                    (if (atBitpanda) "" else if (income) "+" else "-") + amountText(hide, shown, withCurrency = false), style = MaterialTheme.typography.bodyLarge, softWrap = false,
                    color = when {
                        // Grün ist nur eine Einnahme: Rückerstattungen (Yannic 23.12.2026), Überträge vom Sparkonto und Bitcoin-Verkäufe (30.12.2026) sind grau
                        // Überträge vom Lohnkonto weg ebenso (31.12.2026): sie sind keine Ausgabe
                        atBitpanda || (e.isTransfer && !accountPage) || e.isRefund || e.sale || e.incoming || (e.linked > 0 && e.linked == e.amount) -> muted
                        income -> Positive
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }
            // Rechts unter dem Betrag: Gesamtbetrag einer geteilten Zahlung, Originalbetrag in Fremdwährung
            val total = (e.partOf ?: e.amount.takeIf { shown != it })?.let { tr("von {0}", amountText(hide, it, withCurrency = false)) }
            val original = e.foreignAmount?.let { e.currency + " " + amountText(hide, it, withCurrency = false) }
            if (sub.isNotEmpty() || total != null || original != null) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(sub, style = small, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (total != null || original != null) Column(horizontalAlignment = Alignment.End) {
                    listOfNotNull(total, original).forEach { Text(it, style = small, color = muted, softWrap = false) }
                }
            }
            // Nur zum Teil Rückzahlung einer geteilten Zahlung
            if (e.linked > 0 && !repayment) Text(
                tr("Davon Rückzahlung {0}", amountText(hide, e.linked, withCurrency = false)), style = small, color = muted, maxLines = 1,
            )
            // Das Guthaben reichte nicht: den Rest zahlt das Lohnkonto
            if (btc && !e.sale && e.byBitpanda > 0 && !atBitpanda) Text(tr("Davon von Bitpanda {0}", amountText(hide, e.byBitpanda, withCurrency = false)), style = small, color = muted, maxLines = 1)
            if (e.fromGoal > 0) Text(tr("Aus Sparziel {0}", amountText(hide, e.fromGoal, withCurrency = false)), style = small, color = muted, maxLines = 1)
        }
    }
}

/**
 * Betrag rechts in einer Zeile: gross der eigene Anteil, darunter klein «von <Gesamtbetrag>» ([total] = null: nicht geteilt) */
@Composable
internal fun OwnAmount(amount: String, total: String?, color: Color) {
    Column(horizontalAlignment = Alignment.End) {
        Text(amount, style = MaterialTheme.typography.bodyLarge, color = color, softWrap = false)
        if (total != null) Text(
            tr("von {0}", total), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = false,
        )
    }
}
