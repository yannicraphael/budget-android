package ch.privat.budget.ui

import java.time.LocalDate
import java.time.YearMonth

/**
 * Lohnkonto vom Lohn bis zum nächsten Lohn (Yannic, 28.12.2026): Was vor dem Lohn da war und Rückzahlungen für frühere Ausgaben
 * liegen auf dem Konto, sind in diesem Lohnmonat aber nicht gespart. Stand am Ende = [start] + [backTotal] - [fromGoals] + was vom Gesparten auf dem Konto bleibt.
 */
internal data class PayAccount(
    /** Stand am Tag vor dem Lohn, ohne das Guthaben in der Kauf-App (wie auf der Bank) */
    val start: Long,
    /** Fremde Anteile an Ausgaben vor diesem Lohnmonat: eingegangen oder noch offen */
    val back: List<Back>,
    /** Aus Sparzielen bezahlt, ohne dass Geld vom Sparkonto kam (kein Sparkonto) */
    val fromGoals: Long,
    /** In Bitcoin und die Kauf-App gegangen (Verkäufe abgezogen) */
    val btc: Long,
) {
    /** [entry] = die Einnahme, bei [open] die Ausgabe, auf deren Rückzahlung noch gewartet wird */
    data class Back(val entry: Entry, val amount: Long, val open: Boolean)

    val backTotal: Long get() = back.sumOf { it.amount }

    /** Stand am letzten Tag des Lohnmonats, wenn vom Gesparten [left] auf dem Lohnkonto bleibt und noch [planned] aufs Sparkonto geht (FM-27Q1-107) */
    fun end(left: Long, planned: Long = 0): Long = start + backTotal - fromGoals + left - planned
}

internal fun payAccountIn(st: UiState, month: YearMonth): PayAccount {
    val from = st.pay.start(month)
    val first = from.toEpochDay()
    val inMonth = st.entries.filter { st.pay.of(it.date) == month }
    // Dauerauftrag: vom Lohnkonto geht der Monatsbetrag ab, Käufe zahlt danach das Guthaben in der Kauf-App
    val buys = st.entries.filter { it.isBtcBuy }.map { LocalDate.ofEpochDay(it.date) to it.amount }
    val restBefore = st.btcOrder?.restAfter(month.minusMonths(1), from, buys) ?: 0
    val restAfter = st.btcOrder?.restAfter(month, st.pay.end(month).plusDays(1), buys) ?: 0
    val earlier = st.entries.filter { it.type == EntryType.EXPENSE && it.date < first }
    val earlierIds = earlier.map { it.id }.toSet()
    val received = inMonth.filter { it.type == EntryType.INCOME }.mapNotNull { e ->
        e.linkedTo.filter { it.first in earlierIds }.sumOf { it.second }.takeIf { it > 0 }?.let { PayAccount.Back(e, it, open = false) }
    }
    val open = earlier.filter { it.openRefund > 0 }.map { PayAccount.Back(it, it.openRefund, open = true) }
    val goalMoney = st.transfers.filter { it.forBooking != null && st.pay.of(it.date) == month }.sumOf { it.signed }
    return PayAccount(
        start = (st.account?.openingBalance ?: 0) + st.ledger.filter { it.date < first }.sumOf { it.signed } - restBefore,
        back = (received + open).sortedBy { it.entry.date },
        fromGoals = inMonth.sumOf { it.fromGoal } - goalMoney,
        btc = inMonth.filter { it.type == EntryType.BTC }.sumOf { -it.signed } + restAfter - restBefore,
    )
}
