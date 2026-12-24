package ch.privat.budget

import android.app.Application
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.PriceService

class BudgetApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val prices: PriceService by lazy { PriceService(this) }
    val fx: ch.privat.budget.data.FxService by lazy { ch.privat.budget.data.FxService(this) }

    override fun onCreate() {
        super.onCreate()
        ch.privat.budget.util.Lang.load(this)
        // Erinnerungen (Audit 3): nur wenn eingeschaltet, bestehende Planung behalten
        if (ch.privat.budget.notify.ReminderSettings.load(this).enabled) {
            runCatching { ch.privat.budget.notify.ReminderScheduler.schedule(this, keep = true) }
        }
    }
}
