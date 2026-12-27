package ch.privat.budget

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.data.AppDatabase
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Prüft automatisch, dass jede alte Datenbank-Version (1 bis heute) mit allen Migrationen
 * auf die aktuelle Version gebracht werden kann und dabei keine Daten verloren gehen.
 * Room prüft beim Öffnen zusätzlich, dass das Ergebnis genau dem aktuellen Code entspricht.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val schemaDir = listOf(
        File("schemas/ch.privat.budget.data.AppDatabase"),
        File("app/schemas/ch.privat.budget.data.AppDatabase"),
    ).first { it.isDirectory }

    /** Legt eine leere Datenbank genau so an, wie sie Version [version] erzeugt hat. */
    private fun createOld(name: String, version: Int, fill: (SupportSQLiteDatabase) -> Unit = {}) {
        context.deleteDatabase(name)
        val db = JSONObject(File(schemaDir, "$version.json").readText()).getJSONObject("database")
        val cfg = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(name)
            .callback(object : SupportSQLiteOpenHelper.Callback(version) {
                override fun onCreate(d: SupportSQLiteDatabase) {
                    val entities = db.getJSONArray("entities")
                    for (i in 0 until entities.length()) {
                        val e = entities.getJSONObject(i)
                        val table = e.getString("tableName")
                        d.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
                        val idx = e.optJSONArray("indices") ?: continue
                        for (j in 0 until idx.length()) {
                            d.execSQL(idx.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
                        }
                    }
                    val setup = db.getJSONArray("setupQueries")
                    for (i in 0 until setup.length()) d.execSQL(setup.getString(i))
                    fill(d)
                }
                override fun onUpgrade(d: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        FrameworkSQLiteOpenHelperFactory().create(cfg).apply { writableDatabase; close() }
    }

    private fun openCurrent(name: String): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(*AppDatabase.MIGRATIONS)
            .allowMainThreadQueries()
            .build()

    private fun count(db: AppDatabase, sql: String): Long =
        db.openHelper.writableDatabase.query(sql).use { it.moveToFirst(); it.getLong(0) }

    @Test
    fun everyOldVersionMigratesToCurrent() {
        val current = schemaDir.listFiles()!!.mapNotNull { it.nameWithoutExtension.toIntOrNull() }.max()
        for (v in 1..current) {
            val name = "leer-$v.db"
            createOld(name, v)
            val db = openCurrent(name)
            db.openHelper.writableDatabase // führt Migration + Schemaprüfung aus
            db.close()
        }
    }

    @Test
    fun dataFromVersion1Survives() {
        createOld("v1.db", 1) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 100000, 0, 0)")
            d.execSQL("INSERT INTO categories VALUES (1, 'Essen', 'EXPENSE', 0, 0)")
            d.execSQL("INSERT INTO bookings VALUES (1, 1, 1, 'EXPENSE', 2550, 1700000000000, 'Migros', 1700000000000)")
            d.execSQL("INSERT INTO bookings VALUES (2, 1, NULL, 'INCOME', 500000, 1700000000000, '', 1700000000000)")
        }
        val db = openCurrent("v1.db")
        assertEquals(2L, count(db, "SELECT COUNT(*) FROM bookings"))
        assertEquals(502550L, count(db, "SELECT SUM(amount) FROM bookings"))
        assertEquals(100000L, count(db, "SELECT openingBalance FROM accounts WHERE id = 1"))
        db.close()
    }

    @Test
    fun dataFromVersion6Survives() {
        createOld("v6.db", 6) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 0, 0, 0)")
            d.execSQL("INSERT INTO categories VALUES (1, 'Wohnen', 'EXPENSE', 0, 0, 150000)")
            d.execSQL("INSERT INTO bookings VALUES (1, 1, 1, 'EXPENSE', 150000, 1700000000000, '', 1700000000000)")
            d.execSQL("INSERT INTO btc_purchases VALUES (1, 1, 10000, 100000, 1700000000000, '', 1700000000000, 1)")
            d.execSQL("INSERT INTO fixed_costs VALUES (1, 'Miete', 150000, 1, 1)")
            d.execSQL("INSERT INTO settings VALUES ('salary', '600000')")
        }
        val db = openCurrent("v6.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM fixed_costs WHERE nextDue IS NULL AND dueDay IS NULL"))
        assertEquals(150000L, count(db, "SELECT amount FROM fixed_costs"))
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM settings"))
        assertEquals(100000L, count(db, "SELECT sats FROM btc_purchases"))
        assertEquals(150000L, count(db, "SELECT monthlyBudget FROM categories"))
        db.close()
    }

    @Test
    fun fixedCostsFromVersion7StayUnlimited() {
        createOld("v7.db", 7) { d ->
            d.execSQL("INSERT INTO fixed_costs VALUES (1, 'Miete', 150000, 1, NULL, 1, 20000)")
        }
        val db = openCurrent("v7.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM fixed_costs WHERE endMonth IS NULL AND dueDay = 1 AND nextDue = 20000"))
        db.close()
    }

    @Test
    fun btcFromVersion8StaysPurchase() {
        createOld("v8.db", 8) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 0, 0, 0)")
            d.execSQL("INSERT INTO btc_purchases VALUES (1, 1, 10000, 100000, 20000, '', 1700000000000, 0)")
        }
        val db = openCurrent("v8.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM btc_purchases WHERE isSale = 0"))
        assertEquals(0L, count(db, "SELECT COUNT(*) FROM savings_goals"))
        assertEquals(0L, count(db, "SELECT COUNT(*) FROM favorites"))
        db.close()
    }

    @Test
    fun refundCategoriesFromVersion15KeepTheirMeaning() {
        createOld("v15.db", 15) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 0, 0, 0)")
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived) VALUES (1, 'Rückerstattung', 'INCOME', 0, 0)")
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived) VALUES (2, 'Anteil Anna', 'INCOME', 1, 0)")
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived) VALUES (3, 'Lohn', 'INCOME', 2, 0)")
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived) VALUES (4, 'Anteil Haus', 'EXPENSE', 0, 0)")
            d.execSQL("INSERT INTO bookings VALUES (1, 1, 4, 'EXPENSE', 50000, 20000, 'Flug', 1700000000000)")
        }
        val db = openCurrent("v15.db")
        assertEquals(2L, count(db, "SELECT COUNT(*) FROM categories WHERE isRefund = 1 AND id IN (1, 2)"))
        assertEquals(2L, count(db, "SELECT COUNT(*) FROM categories WHERE isRefund = 0"))
        // Bestehende Buchungen bleiben ungeteilt
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM bookings WHERE amount = 50000 AND sharePct IS NULL AND shareAmount IS NULL AND refundCategoryId IS NULL"))
        assertEquals(0L, count(db, "SELECT COUNT(*) FROM repayments"))
        db.close()
    }

    @Test
    fun fixedCostsFromVersion9BecomeCardPayments() {
        createOld("v9.db", 9) { d ->
            d.execSQL("INSERT INTO fixed_costs VALUES (1, 'Miete', 150000, 1, NULL, 22, 20000, NULL)")
        }
        val db = openCurrent("v9.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM fixed_costs WHERE standingOrder = 0 AND dueDay = 22"))
        db.close()
    }

    @Test
    fun bookingsFromVersion19StayInFrancs() {
        createOld("v19.db", 19) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 0, 0, 0)")
            d.execSQL("INSERT INTO bookings (id, accountId, kind, amount, date, note, createdAt) VALUES (1, 1, 'EXPENSE', 1590, 20000, 'Tacos', 1700000000000)")
        }
        val db = openCurrent("v19.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM bookings WHERE amount = 1590 AND currency IS NULL AND foreignAmount IS NULL"))
        db.close()
    }

    @Test
    fun bookingsFromVersion20StayUnlinked() {
        createOld("v20.db", 20) { d ->
            d.execSQL("INSERT INTO accounts VALUES (1, 'Lohnkonto', 'CHECKING', 0, 0, 0)")
            d.execSQL("INSERT INTO bookings (id, accountId, kind, amount, date, note, createdAt) VALUES (1, 1, 'EXPENSE', 9500, 20000, 'Strom', 1700000000000)")
        }
        val db = openCurrent("v20.db")
        // Ältere Zahlungen erkennt die App weiter selbst
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM bookings WHERE amount = 9500 AND fixedId IS NULL AND fixedMonth IS NULL"))
        db.close()
    }

    @Test
    fun budgetsFromVersion18CountFully() {
        createOld("v18.db", 18) { d ->
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived, monthlyBudget, budgetYearly) VALUES (1, 'Ferien', 'EXPENSE', 0, 0, 600000, 1)")
        }
        val db = openCurrent("v18.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM categories WHERE monthlyBudget = 600000 AND budgetYearly = 1 AND budgetExpected IS NULL"))
        db.close()
    }

    @Test
    fun budgetsFromVersion21ApplyToAllMonths() {
        createOld("v21.db", 21) { d ->
            d.execSQL("INSERT INTO categories (id, name, kind, sortOrder, archived, monthlyBudget, budgetYearly, budgetExpected) VALUES (1, 'Essen', 'EXPENSE', 0, 0, 60000, 0, 50000)")
        }
        val db = openCurrent("v21.db")
        assertEquals(1L, count(db, "SELECT COUNT(*) FROM categories WHERE monthlyBudget = 60000 AND budgetExpected = 50000 AND budgetEarlier IS NULL"))
        db.close()
    }
}
