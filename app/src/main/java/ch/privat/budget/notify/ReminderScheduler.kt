package ch.privat.budget.notify

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Plant die tägliche Prüfung zur gewählten Uhrzeit. Ein einmaliger Auftrag, der sich nach dem Lauf für den
 * nächsten Tag neu plant (genauer als ein Intervall). WorkManager plant nach einem Neustart selbst neu.
 */
object ReminderScheduler {
    private const val WORK = "reminders"

    /** keep = true: bestehende Planung behalten (App-Start); false: neu planen (Einstellung geändert, nach dem Lauf) */
    fun schedule(context: Context, keep: Boolean = false) {
        val prefs = ReminderSettings.load(context)
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        if (!prefs.enabled) {
            wm.cancelUniqueWork(WORK)
            return
        }
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(prefs.hour, prefs.minute)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(WORK, if (keep) ExistingWorkPolicy.KEEP else ExistingWorkPolicy.REPLACE, request)
    }
}

/** Einstellungen der Mitteilungen: gerätebezogen in SharedPreferences "ui", nicht in der Datensicherung */
object ReminderSettings {
    private const val ON = "remindersOn"
    private const val HOUR = "remindHour"
    private fun kindKey(k: ReminderKind) = "remind_" + k.name

    fun load(context: Context): ReminderPrefs {
        val p = context.getSharedPreferences("ui", Context.MODE_PRIVATE)
        return ReminderPrefs(
            enabled = p.getBoolean(ON, false),
            kinds = ReminderKind.entries.filter { p.getBoolean(kindKey(it), true) }.toSet(),
            hour = p.getInt(HOUR, 18).coerceIn(0, 23),
        )
    }

    fun setEnabled(context: Context, on: Boolean) = edit(context) { putBoolean(ON, on) }
    fun setKind(context: Context, kind: ReminderKind, on: Boolean) = edit(context) { putBoolean(kindKey(kind), on) }
    fun setHour(context: Context, hour: Int) = edit(context) { putInt(HOUR, hour.coerceIn(0, 23)) }

    private fun edit(context: Context, block: android.content.SharedPreferences.Editor.() -> Unit) {
        context.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().apply(block).apply()
        ReminderScheduler.schedule(context)
    }
}
