package ch.privat.budget.notify

import ch.privat.budget.util.tr
import ch.privat.budget.ui.DueItem
import ch.privat.budget.ui.DueKind
import java.time.LocalDate

/** Arten von Mitteilungen (Audit 3, Entscheid 2), je einzeln abschaltbar */
enum class ReminderKind { SALARY, BTC, FIXED, REVIEW }

data class ReminderPrefs(
    val enabled: Boolean,
    val kinds: Set<ReminderKind> = ReminderKind.entries.toSet(),
    val hour: Int = 18,
    val minute: Int = 0,
)

/** Was heute gemeldet wird: Art → Anzahl. Leer = keine Mitteilung. */
data class Reminder(val kinds: Map<ReminderKind, Int>) {
    val isEmpty get() = kinds.isEmpty()
}

/**
 * Rechnet aus den offenen Posten («Fällig», dieselbe Rechnung wie auf der Übersicht), was heute gemeldet wird.
 * Nur was heute fällig ist, auch wenn davor noch Älteres offen ist: Verpasstes zeigt die App beim Öffnen ohnehin. Nie Beträge oder Namen (Sperrbildschirm).
 */
object Reminders {
    fun forToday(open: List<DueItem>, reviewDueToday: Boolean, prefs: ReminderPrefs, today: LocalDate): Reminder {
        if (!prefs.enabled) return Reminder(emptyMap())
        val todays = open.filter { it.date == today || it.last == today }
        val counts = buildMap {
            val salary = todays.count { it.kind == DueKind.SALARY || it.kind == DueKind.SALARY13 }
            if (salary > 0) put(ReminderKind.SALARY, salary)
            val btc = todays.count { it.kind == DueKind.BTC }
            if (btc > 0) put(ReminderKind.BTC, btc)
            val fixed = todays.count { it.kind == DueKind.FIXED }
            if (fixed > 0) put(ReminderKind.FIXED, fixed)
            if (reviewDueToday) put(ReminderKind.REVIEW, 1)
        }.filterKeys { it in prefs.kinds }
        return Reminder(counts)
    }

    fun title(r: Reminder): String {
        val parts = mutableListOf<String>()
        if (ReminderKind.SALARY in r.kinds) parts += tr("Lohn")
        if (ReminderKind.BTC in r.kinds) parts += tr("Bitcoin-Kauf")
        r.kinds[ReminderKind.FIXED]?.let { parts += if (it == 1) tr("1 Zahlung") else tr("{0} Zahlungen", it) }
        return when {
            parts.isEmpty() && ReminderKind.REVIEW in r.kinds -> tr("Monatsrückblick")
            parts.size == 1 && ReminderKind.SALARY in r.kinds -> tr("Lohn eingegangen?")
            parts.size == 1 && ReminderKind.BTC in r.kinds -> tr("Bitcoin-Kauf")
            else -> tr("{0} fällig", parts.joinToString(", ").replaceLast(", ", tr(" und ")))
        }
    }

    fun text(r: Reminder): String = when {
        r.kinds.keys == setOf(ReminderKind.REVIEW) -> tr("Der Monatsrückblick ist bereit.")
        r.kinds.keys == setOf(ReminderKind.SALARY) -> tr("Lohn erfassen")
        r.kinds.keys == setOf(ReminderKind.BTC) -> tr("Heute ist dein Kauftag.")
        else -> tr("Zum Erfassen antippen.")
    }

    private fun String.replaceLast(old: String, new: String): String {
        val i = lastIndexOf(old)
        return if (i < 0) this else substring(0, i) + new + substring(i + old.length)
    }
}
