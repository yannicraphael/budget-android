package ch.privat.budget.notify

import ch.privat.budget.util.tr
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ch.privat.budget.BudgetApplication
import ch.privat.budget.MainActivity
import ch.privat.budget.R
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.ui.DueList
import ch.privat.budget.ui.buildEntries
import ch.privat.budget.util.PayPeriods
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Einmal am Tag (zur gewählten Uhrzeit): liest nur die eigene Datenbank, kein Internet, nichts wird gebucht.
 * Dieselbe Fälligkeitsrechnung wie «Fällig» auf der Übersicht, damit beides nie widerspricht.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        try {
            val prefs = ReminderSettings.load(ctx)
            if (prefs.enabled) {
                val today = LocalDate.now()
                val ui = ctx.getSharedPreferences("ui", Context.MODE_PRIVATE)
                // Höchstens eine Mitteilung pro Tag
                if (ui.getString("remindedOn", "") != today.toString()) {
                    val r = compute(ctx, prefs, today)
                    if (!r.isEmpty && show(ctx, r)) ui.edit().putString("remindedOn", today.toString()).apply()
                }
            }
        } finally {
            ReminderScheduler.schedule(ctx)
        }
        return Result.success()
    }

    private suspend fun compute(ctx: Context, prefs: ReminderPrefs, today: LocalDate): Reminder {
        val db = (ctx as BudgetApplication).database
        ch.privat.budget.util.BitpandaAccount.ensure(db, today)
        val account = db.accounts().first()
        val bitpanda = db.accounts().all().firstOrNull { it.type == ch.privat.budget.data.AccountType.BITPANDA }
        val moves = ch.privat.budget.ui.transferEntries(db.transfers().all(), account, bitpanda)
        val own = db.bookings().observeAll().first().filter { it.accountId == account?.id }
        val btc = db.btc().all()
        val ownBtc = btc.filter { (it.accountId == account?.id || it.accountId == bitpanda?.id) && !it.isOpening }
        val entries = buildEntries(own, ownBtc, db.repayments().all(), today, bitpanda, moves)
        val categories = db.categories().all()
        val settings = db.settings().all().associate { it.key to it.value }
        val lastBtc = btc.filter { !it.isOpening && !it.isSale }.maxWithOrNull(compareBy({ it.date }, { it.id }))?.chfAmount
        val open = DueList.compute(settings, db.fixedCosts().all(), entries, categories, lastBtc,
            ch.privat.budget.util.SavingsAccount.open(db.goals().all(), ch.privat.budget.ui.goalSpent(entries, if (db.accounts().all().any { it.type == ch.privat.budget.data.AccountType.SAVINGS }) today else null)), today, moves.takeIf { bitpanda != null }).open
        // Monatsrückblick: am Tag nach Beginn des neuen Lohnmonats, wenn der letzte Monat noch nicht als erledigt markiert ist
        val pay = PayPeriods(
            ch.privat.budget.ui.salaryDates(settings, categories, entries),
            settings[SettingKeys.SALARY_DAY]?.toIntOrNull()?.takeIf { it in 1..31 },
        )
        val cur = pay.of(today)
        val prev = cur.minusMonths(1)
        val dismissed = ctx.getSharedPreferences("ui", Context.MODE_PRIVATE).getString("reviewDismissed", "")
        val hadMonth = entries.any { (it.type == BookingKind.INCOME || it.type == BookingKind.EXPENSE) && pay.of(it.date) == prev }
        // Im Januar zeigt die App zuerst den Jahresrückblick und hält den Monatsrückblick zurück: dann auch keine Mitteilung (FM-27Q1-203)
        val lastYear = today.year - 1
        val yearPending = today.monthValue == 1 && ctx.getSharedPreferences("ui", Context.MODE_PRIVATE).getInt("yearReviewDismissed", 0) != lastYear &&
            entries.any { (it.type == BookingKind.INCOME || it.type == BookingKind.EXPENSE) && LocalDate.ofEpochDay(it.date).year == lastYear }
        val review = hadMonth && !yearPending && pay.start(cur).plusDays(1) == today && dismissed != prev.toString()
        return Reminders.forToday(open, review, prefs, today)
    }

    private fun show(ctx: Context, r: Reminder): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 26) {
            ctx.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL, tr("Erinnerungen"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = tr("Lohntag, Bitcoin-Kauf, fällige Zahlungen und Monatsrückblick")
                },
            )
        }
        val open = PendingIntent.getActivity(
            ctx, 0,
            // Wie ein Antippen des App-Symbols: holt die offene App nach vorn, eine angefangene Eingabe bleibt (FM-27Q1-066)
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClass(ctx, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        // Auf dem Sperrbildschirm nur «SpendSense: Erinnerung»
        val public = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SpendSense")
            .setContentText(tr("Erinnerung"))
            .build()
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(Reminders.title(r))
            .setContentText(Reminders.text(r))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .build()
        return runCatching { nm.notify(NOTIFICATION_ID, n); true }.getOrDefault(false)
    }

    companion object {
        const val CHANNEL = "reminders"
        private const val NOTIFICATION_ID = 1
    }
}
