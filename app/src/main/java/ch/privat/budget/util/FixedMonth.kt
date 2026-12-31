package ch.privat.budget.util

import ch.privat.budget.data.FixedCost
import java.time.LocalDate
import java.time.YearMonth

/**
 * Fixkosten eines Monats als Abhakliste (statt Budget-Balken für Miete & Co.).
 * Bezahlt heisst: Im Monat gibt es eine passende Buchung (gleiche Kategorie oder Notiz = Name, Betrag ±10 %),
 * mit Datum bis heute. Eine passende Buchung mit späterem Datum gilt als «vorerfasst».
 * Der Termin in «Mein Plan» allein macht nichts zu «bezahlt» (Fehler, von Yannic gefunden: Steuern per 22. waren abgehakt).
 */
object FixedMonth {
    enum class Status { PAID, PLANNED, OPEN }

    /** Buchung, wie sie für den Abgleich gebraucht wird */
    data class Booking(
        val id: Long, val date: LocalDate, val amount: Long, val categoryId: Long?, val note: String,
        /** Eigener Anteil, wenn die Buchung selbst geteilt ist (DB-Version 16), sonst null */
        val own: Long? = null,
        /** Eigener Anteil einer geteilten Buchung zum Anzeigen, samt dem Teil aus einem Sparziel */
        val share: Long? = null,
        /** Fest zugeordnete Fixkost: null = am Betrag und Namen erkennen, 0 = gehört zu keiner */
        val fixedId: Long? = null,
        /** Monat des bezahlten Termins, null = der nächstgelegene */
        val fixedMonth: YearMonth? = null,
    )

    /** [planned] = Betrag laut Mein Plan; [amount] = tatsächlich gebucht, wenn bezahlt (F29: Krankenkasse im Januar teurer) */
    data class Item(val cost: FixedCost, val amount: Long, val date: LocalDate?, val status: Status, val planned: Long = amount,
        /** Zugeordnete Buchung und ihr eigener Anteil (null = Buchung ohne Anteil) */
        val bookingId: Long? = null, val own: Long? = null,
        /** Kalendermonat der Zahlung: ab ihm gilt ein übernommener Betrag */
        val month: YearMonth? = null,
        /** Anteil der geteilten Buchung zum Anzeigen (null = Anteil laut Mein Plan) */
        val share: Long? = null,
        /** Kategorie, deren Ausgaben die Zahlung enthält: bei fester Zuordnung die der Buchung */
        val categoryId: Long? = cost.categoryId,
    ) {
        /** Mein Anteil für die Liste; ohne Teilung der ganze Betrag */
        val mine: Long get() = share ?: cost.own(amount)
        /** Was als Ausgabe zählt: der eigene Anteil der Buchung, sonst der ganze Betrag */
        val counted: Long get() = own ?: amount
        val done: Boolean get() = status == Status.PAID
        /** Bezahlt, aber mit anderem Betrag als im Plan */
        val changed: Boolean get() = status != Status.OPEN && amount != planned
    }

    /** Stufen des Abgleichs, beste zuerst; jede Buchung gehört höchstens zu einer Fixkost */
    private enum class Match(val loose: Boolean) { NAME(false), EXACT(false), CLOSE(false), LOOSE_NAME(true), LOOSE(true) }

    private fun fits(f: FixedCost, amount: Long, b: Booking, level: Match): Boolean {
        // Auch mit Zusatz: «Swisscom - Handy» gehört zur Fixkost «Swisscom»
        val named = BookingName.matches(b.note, f.name)
        val diff = kotlin.math.abs(b.amount - amount)
        if (f.categoryId == null) return level == Match.NAME && named && diff * 10 <= amount
        if (b.categoryId != f.categoryId) return false
        return when (level) {
            Match.NAME -> named && diff * 10 <= amount
            Match.EXACT -> diff == 0L
            Match.CLOSE -> diff * 10 <= amount
            // Strom oder Handy schwanken stark: mit dem Namen reicht die halbe Höhe (Audit 7, Nr. 1)
            Match.LOOSE_NAME -> named && diff * 2 <= amount
            Match.LOOSE -> diff * 4 <= amount
        }
    }

    /** Fest zugeordnete Fixkost der Buchung; gibt es sie nicht mehr, gilt wieder die Erkennung */
    private fun pinned(fixed: List<FixedCost>, b: Booking): FixedCost? = b.fixedId?.let { id -> fixed.firstOrNull { it.id == id } }

    /** Darf die App selbst erkennen, wozu die Buchung gehört? */
    private fun auto(fixed: List<FixedCost>, b: Booking): Boolean = b.fixedId == null || (b.fixedId != 0L && pinned(fixed, b) == null)

    /**
     * Monat des Termins, der einer Zahlung am [date] am nächsten liegt; null = Fixkost ohne Termin.
     * [paid] = schon bezahlte Zahlungen: dann gilt der nächste offene Termin danach (im Dezember schon die Januar-Rechnung bezahlt).
     */
    fun monthNear(f: FixedCost, date: LocalDate, paid: Set<Pair<Long, YearMonth>> = emptySet()): YearMonth? {
        val next = f.nextDue?.let { LocalDate.ofEpochDay(it) } ?: return null
        val step = f.intervalMonths.coerceAtLeast(1).toLong()
        val diff = java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(next), YearMonth.from(date))
        val base = YearMonth.from(next).plusMonths(Math.floorDiv(diff, step) * step)
        return listOf(base.minusMonths(step), base, base.plusMonths(step))
            .minByOrNull { kotlin.math.abs(date.toEpochDay() - f.payDate(Recurring.dayIn(it, f.dueDay ?: next.dayOfMonth)).toEpochDay()) }
            ?.let { near -> generateSequence(near) { it.plusMonths(step) }.take(13).firstOrNull { (f.id to it) !in paid } ?: near }
    }

    /**
     * Schon gebuchte oder vorerfasste Zahlungen rund um ihren Zahltag (Fixkost, Monat des Termins), für «Fällig» und «Frei bis zum Lohn».
     * Höchstens 10 Tage zu früh oder 5 Tage zu spät, bei abweichendem Betrag (±25 %) höchstens 5 Tage daneben.
     * Die letzte schon abgehakte Zahlung zählt mit, damit ihre Buchung nicht eine andere Fixkost der gleichen Kategorie abhakt.
     */
    fun booked(fixed: List<FixedCost>, expenses: List<Booking>, until: LocalDate): Set<Pair<Long, YearMonth>> =
        bookedOn(fixed, expenses, until).keys

    /** Wie [booked], dazu der Tag der zugeordneten Buchung */
    fun bookedOn(fixed: List<FixedCost>, expenses: List<Booking>, until: LocalDate): Map<Pair<Long, YearMonth>, LocalDate> {
        data class Payment(val cost: FixedCost, val amount: Long, val date: LocalDate, val month: YearMonth)
        val payments = fixed.flatMap { f ->
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            if (next == null || f.dueDay == null) emptyList() else {
                val step = f.intervalMonths.coerceAtLeast(1)
                (generateSequence(Recurring.dayIn(YearMonth.from(next).minusMonths(step.toLong()), f.dueDay)) { Recurring.nextDue(it, f.dueDay, step) })
                    .takeWhile { it <= next || !f.payDate(it).isAfter(until) }.take(26)
                    .filter { f.activeIn(YearMonth.from(it)) }
                    .map { d -> YearMonth.from(d).let { m -> Payment(f.at(m), f.at(m).amount, f.payDate(d), m) } }.toList()
            }
        }.sortedBy { it.date }
        val open = expenses.filter { auto(fixed, it) }.toMutableList()
        val out = mutableMapOf<Pair<Long, YearMonth>, LocalDate>()
        // Fest Zugeordnetes zuerst, egal an welchem Tag und mit welchem Betrag
        expenses.forEach { b ->
            val f = pinned(fixed, b) ?: return@forEach
            (b.fixedMonth?.takeIf { f.nextDue != null } ?: monthNear(f, b.date))?.let { out.putIfAbsent(f.id to it, b.date) }
        }
        for (level in Match.entries) payments.forEach { p ->
            val key = p.cost.id to p.month
            if (key in out) return@forEach
            open.filter { b ->
                val days = b.date.toEpochDay() - p.date.toEpochDay()
                days in (if (level.loose) -5L else -10L)..5L && fits(p.cost, p.amount, b, level)
            }.minByOrNull { kotlin.math.abs(it.date.toEpochDay() - p.date.toEpochDay()) }?.let { open.remove(it); out[key] = it.date }
        }
        return out
    }

    /**
     * Zahlungen, die rund um den Lohntag schon in einem anderen Lohnmonat als [from, to] gebucht sind (Termin am 22., gebucht am 21.):
     * dort zählen sie, hier dürfen sie nicht nochmals als offen gelten (Yannic 23.12.2026).
     */
    fun bookedElsewhere(fixed: List<FixedCost>, from: LocalDate, to: LocalDate, expenses: List<Booking>): Set<Pair<Long, YearMonth>> =
        bookedOn(fixed, expenses, to).filterValues { it.isBefore(from) || it.isAfter(to) }.keys

    /**
     * Erledigte Zahlungen für «Frei bis zum Lohn»: [booked], dazu alles, was die Liste unter Monat als bezahlt oder vorerfasst zeigt
     * ([items] des laufenden Lohnmonats). Sonst steht eine Zahlung weit neben ihrem Termin dort mit Haken und hier als offen (Yannic 23.12.2026).
     * [due] = was «Fällig» gerade verlangt (Fixkost, Monat des Termins): das bleibt offen, bis es gebucht oder übersprungen ist.
     */
    fun settled(booked: Set<Pair<Long, YearMonth>>, items: List<Item>, due: Set<Pair<Long, YearMonth>>): Set<Pair<Long, YearMonth>> =
        booked + (items.filter { it.status != Status.OPEN }.mapNotNull { i -> i.month?.let { i.cost.id to it } } - due)

    /**
     * Zu welcher Fixkost eine einzelne Zahlung gehört, mit Betrag und Anteil ihres Monats (Yannic 25.12.2026: der Anteil aus Mein Plan gilt
     * auch, wenn er die Fixkost über «+» erfasst). Gleiche Reihenfolge und Tage wie [bookedOn], bei anderem Betrag nur mit dem Namen.
     * Ohne Termin muss Name oder Betrag genau stimmen. [taken] = Zahlungen, die schon eine Buchung haben.
     */
    fun costOf(fixed: List<FixedCost>, b: Booking, taken: Set<Pair<Long, YearMonth>> = emptySet()): FixedCost? = matchOf(fixed, b, taken)?.first

    /** Wie [costOf], dazu der Monat des Termins (ohne Termin der Monat der Buchung) */
    fun matchOf(fixed: List<FixedCost>, b: Booking, taken: Set<Pair<Long, YearMonth>> = emptySet()): Pair<FixedCost, YearMonth>? {
        val month = YearMonth.from(b.date)
        pinned(fixed, b)?.let { f -> return (b.fixedMonth ?: monthNear(f, b.date) ?: month).let { f.at(it) to it } }
        if (!auto(fixed, b)) return null
        val payments = fixed.flatMap { f ->
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            (if (next == null) listOf(month) else listOf(month.minusMonths(1), month, month.plusMonths(1)))
                .filter { cm -> f.activeIn(cm) && (f.id to cm) !in taken }
                .mapNotNull<YearMonth, Triple<FixedCost, Long?, YearMonth>> { cm ->
                    if (next == null) return@mapNotNull Triple(f.at(cm), null, cm)
                    val diff = java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(next), cm)
                    if (Math.floorMod(diff, f.intervalMonths.coerceAtLeast(1).toLong()) != 0L) null
                    else Triple(f.at(cm), b.date.toEpochDay() - f.payDate(Recurring.dayIn(cm, f.dueDay ?: next.dayOfMonth)).toEpochDay(), cm)
                }
        }
        for (level in listOf(Match.NAME, Match.EXACT, Match.CLOSE, Match.LOOSE_NAME)) payments.filter { (f, days) ->
            (if (days == null) level == Match.NAME || level == Match.EXACT else days in (if (level.loose) -5L else -10L)..5L) && fits(f, f.amount, b, level)
        }.minByOrNull { (_, days) -> kotlin.math.abs(days ?: 0) }?.let { return it.first to it.third }
        return null
    }

    /** Fällige Zahlung: Fixkost mit dem Betrag ihres Monats */
    private data class Due(val cost: FixedCost, val amount: Long, val date: LocalDate?, val month: YearMonth)

    fun items(fixed: List<FixedCost>, m: YearMonth, expenses: List<Booking>, today: LocalDate): List<Item> =
        items(fixed, m, m.atDay(1), m.atEndOfMonth(), expenses, today)

    /**
     * Fixkosten im Zeitraum [from, to] (Lohnmonat m: vom Lohn bis zum Tag vor dem nächsten Lohn).
     * Eine Fixkost mit Termin gehört dorthin, wo ihr Zahltag liegt (Miete am 1. Dez. zählt zum November-Lohn).
     * Ohne Termin zählt sie gleichmässig im Monat m.
     */
    fun items(fixed: List<FixedCost>, m: YearMonth, from: LocalDate, to: LocalDate, expenses: List<Booking>, today: LocalDate): List<Item> {
        val inRange = expenses.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }.toMutableList()
        // Auch der Monat danach: ein Dauerauftrag am 1. geht am Wochenende schon am Freitag davor ab (FM-27Q1-171)
        val months = generateSequence(YearMonth.from(from)) { it.plusMonths(1) }.takeWhile { it <= YearMonth.from(to).plusMonths(1) }.toList()
        val due = fixed.flatMap { f ->
            val next = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            if (next == null) {
                val amount = FixedSchedule.amountIn(f, m)
                if (amount > 0) listOf(Due(f.at(m), amount, null, m)) else emptyList()
            } else months.mapNotNull { cm ->
                val amount = FixedSchedule.amountIn(f, cm, backward = true)
                if (amount <= 0) return@mapNotNull null
                val nominal = if (YearMonth.from(next) == cm) next else cm.atDay((f.dueDay ?: next.dayOfMonth).coerceIn(1, cm.lengthOfMonth()))
                val date = f.payDate(nominal)
                if (date.isBefore(from) || date.isAfter(to)) null else Due(f.at(cm), amount, date, cm)
            }
        }
        // Termin vor der nächsten Zahlung: nur zeigen, wenn wirklich bezahlt (z. B. Miete schon gebucht, Termin weitergerückt).
        // Sonst beginnt die Fixkost erst später (Yannic: Steuern ab Januar standen im November als fällig).
        val beforeNext = due.map { (f, _, date, month) ->
            date != null && f.nextDue != null && month < YearMonth.from(LocalDate.ofEpochDay(f.nextDue))
        }
        // Erst passende Beträge (±10 %), dann F29: Buchung in der Kategorie der Fixkost mit anderem Betrag (±25 %),
        // z. B. neue Krankenkassenprämie. Sonst bliebe die Fixkost offen und die Buchung zählte doppelt.
        // Vor der nächsten Zahlung nur passende Beträge oder der Name (andere Steuerzahlungen vor dem Start bleiben normale Ausgaben).
        // Mehrere ähnliche Fixkosten in einer Kategorie (z. B. zwei Versicherungen): zuerst die Buchung mit dem Namen, dann der genaue Betrag.
        val matches = arrayOfNulls<Booking>(due.size)
        // Fest Zugeordnetes zuerst. Ohne passenden Termin im Zeitraum (zu früh, zu spät oder in Raten bezahlt) steht es als eigene Zeile da.
        val extra = mutableListOf<Item>()
        inRange.filter { !auto(fixed, it) }.forEach { b ->
            inRange.remove(b)
            val f = pinned(fixed, b) ?: return@forEach
            val term = if (f.nextDue == null) null else b.fixedMonth ?: monthNear(f, b.date)
            val own = due.indices.filter { due[it].cost.id == f.id && (due[it].date == null || due[it].month == term) }
            val free = own.firstOrNull { matches[it] == null }
            if (free != null) matches[free] = b else {
                val month = term ?: m
                val cost = f.at(month)
                val again = own.isNotEmpty() || extra.any { it.cost.id == f.id && it.month == month }
                extra += Item(cost, b.amount, b.date, if (b.date.isAfter(today)) Status.PLANNED else Status.PAID,
                    planned = if (again) b.amount else cost.amount, bookingId = b.id, own = b.own, month = month, share = b.share, categoryId = b.categoryId)
            }
        }
        // Zwei Termine derselben Fixkost im Zeitraum (1. April und, vor dem Wochenende, der vom 1. Mai): zuerst der noch offene, jeder mit der
        // Buchung, die ihm am nächsten liegt
        val twice = due.groupBy { it.cost.id }.filterValues { it.size > 1 }.keys
        val order = due.indices.sortedBy { due[it].cost.id in twice && beforeNext[it] }
        for (level in Match.entries) order.forEach { i ->
            val (f, amount, date) = due[i]
            if (matches[i] == null && !(level == Match.LOOSE && beforeNext[i])) {
                val fitting = inRange.filter { b -> fits(f, amount, b, level) }
                matches[i] = (if (date != null && f.id in twice) fitting.minByOrNull { kotlin.math.abs(it.date.toEpochDay() - date.toEpochDay()) } else fitting.firstOrNull())
                    ?.also { inRange.remove(it) }
            }
        }
        return due.mapIndexedNotNull { i, (f, amount, date, month) ->
            val match = matches[i]
            if (match != null) {
                // Bezahlt zählt mit dem gebuchten Betrag; weicht er vom Plan ab, bietet die Liste «Betrag übernehmen» an
                Item(f, match.amount, match.date, if (match.date.isAfter(today)) Status.PLANNED else Status.PAID, 
                    // Ohne Termin steht im Monat nur der umgerechnete Teil, verglichen wird mit der ganzen Zahlung
                    planned = if (date == null && match.fixedId != null) f.amount else amount, bookingId = match.id, own = match.own, month = month, share = match.share,
                    categoryId = if (match.fixedId != null) match.categoryId else f.categoryId)
            } else if (beforeNext[i]) null else Item(f, amount, date, Status.OPEN, month = month)
        }.plus(extra).sortedWith(compareByDescending<Item> { it.amount }.thenBy { it.cost.name.lowercase() })
    }
}
