package ch.privat.budget.notify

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
 * Nur Posten mit Datum heute: Verpasstes zeigt die App beim Öffnen ohnehin. Nie Beträge oder Namen (Sperrbildschirm).
 */
object Reminders {
    fun forToday(open: List<DueItem>, reviewDueToday: Boolean, prefs: ReminderPrefs, today: LocalDate): Reminder {
        if (!prefs.enabled) return Reminder(emptyMap())
        val todays = open.filter { it.date == today }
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
        if (ReminderKind.SALARY in r.kinds) parts += "Lohn"
        if (ReminderKind.BTC in r.kinds) parts += "Bitcoin-Kauf"
        r.kinds[ReminderKind.FIXED]?.let { parts += if (it == 1) "1 Zahlung" else "$it Zahlungen" }
        return when {
            parts.isEmpty() && ReminderKind.REVIEW in r.kinds -> "Monatsrückblick"
            parts.size == 1 && ReminderKind.SALARY in r.kinds -> "Lohn eingegangen?"
            parts.size == 1 && ReminderKind.BTC in r.kinds -> "Bitcoin-Kauf"
            else -> parts.joinToString(", ").replaceLast(", ", " und ") + " fällig"
        }
    }

    fun text(r: Reminder): String = when {
        r.kinds.keys == setOf(ReminderKind.REVIEW) -> "Wie lief der letzte Monat? Der Rückblick wartet auf der Übersicht."
        r.kinds.keys == setOf(ReminderKind.SALARY) -> "Jetzt erfassen, damit «Frei bis zum Lohn» stimmt."
        r.kinds.keys == setOf(ReminderKind.BTC) -> "Heute ist dein Kauftag."
        else -> "Zum Erfassen antippen."
    }

    private fun String.replaceLast(old: String, new: String): String {
        val i = lastIndexOf(old)
        return if (i < 0) this else substring(0, i) + new + substring(i + old.length)
    }
}
