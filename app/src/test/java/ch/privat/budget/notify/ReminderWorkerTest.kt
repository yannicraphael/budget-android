package ch.privat.budget.notify

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import ch.privat.budget.BudgetApplication
import ch.privat.budget.data.FixedCost
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Der tägliche Lauf der Mitteilungen von Anfang bis Ende, mit echter Datenbank */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReminderWorkerTest {
    private val app: BudgetApplication = ApplicationProvider.getApplicationContext()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val shown: List<Notification> get() = shadowOf(manager).allNotifications

    @Before fun prepare() {
        WorkManagerTestInitHelper.initializeTestWorkManager(app)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        app.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().clear().commit()
        runBlocking {
            app.database.fixedCosts().all().forEach { app.database.fixedCosts().delete(it) }
            app.database.fixedCosts().insert(
                FixedCost(name = "Geheime Miete", amount = 123_400, intervalMonths = 1, categoryId = null, dueDay = LocalDate.now().dayOfMonth, nextDue = LocalDate.now().toEpochDay()),
            )
        }
    }

    private fun run() = runBlocking {
        assertEquals(ListenableWorker.Result.success(), TestListenableWorkerBuilder<ReminderWorker>(app).build().doWork())
    }

    private fun planned() = WorkManager.getInstance(app).getWorkInfosForUniqueWork("reminders").get().count { !it.state.isFinished }

    @Test fun `meldet einmal am Tag, ohne Name und Betrag, und plant den nächsten Lauf`() {
        ReminderSettings.setEnabled(app, true)
        run()
        assertEquals(1, shown.size)
        val text = shown[0].extras.keySet().joinToString { "${shown[0].extras.get(it)}" }
        assertFalse(text, "Miete" in text || "1234" in text || "1'234" in text)
        assertEquals(1, planned())

        manager.cancelAll()
        run()
        assertTrue("zweite Mitteilung am gleichen Tag", shown.isEmpty())
    }

    @Test fun `ausgeschaltet meldet und plant nichts`() {
        ReminderSettings.setEnabled(app, true)
        ReminderSettings.setEnabled(app, false)
        run()
        assertTrue(shown.isEmpty())
        assertEquals(0, planned())
    }

    /** FM-27Q1-066: antippen holt die offene App nach vorn und baut sie nicht neu auf */
    @Test fun `antippen verwirft keine offene Eingabe`() {
        ReminderSettings.setEnabled(app, true)
        run()
        val intent = shadowOf(shown[0].contentIntent).savedIntent
        assertEquals(0, intent.flags and android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val info = app.packageManager.getActivityInfo(android.content.ComponentName(app, ch.privat.budget.MainActivity::class.java), 0)
        assertEquals(android.content.pm.ActivityInfo.LAUNCH_SINGLE_TOP, info.launchMode)
    }
}
