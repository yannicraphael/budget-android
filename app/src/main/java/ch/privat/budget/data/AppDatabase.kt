package ch.privat.budget.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Account::class, Category::class, Booking::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accounts(): AccountDao
    abstract fun categories(): CategoryDao
    abstract fun bookings(): BookingDao

    companion object {
        // Neue Versionen: hier Migrationen ergänzen (MIGRATION_1_2 usw.). Nie Daten löschen.
        private val MIGRATIONS = arrayOf<androidx.room.migration.Migration>()

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "spendsense.db")
                .addMigrations(*MIGRATIONS)
                .addCallback(Seed)
                .build()
    }

    /** Erstbefüllung: Lohnkonto und Standardkategorien (nur beim allerersten Start). */
    private object Seed : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT INTO accounts (name, type, openingBalance, sortOrder, archived) VALUES ('Lohnkonto', 'CHECKING', 0, 0, 0)")
            val expenses = listOf(
                "Wohnen", "Lebensmittel", "Restaurant & Ausgang", "Verkehr", "Krankenkasse & Gesundheit",
                "Versicherungen", "Abos & Telefon", "Freizeit & Hobby", "Kleidung", "Ferien & Reisen",
                "Geschenke", "Steuern", "Diverses",
            )
            val income = listOf("Lohn", "Bonus & 13. Monatslohn", "Rückerstattung", "Nebeneinkünfte", "Diverses")
            expenses.forEachIndexed { i, n -> insertCategory(db, n, BookingKind.EXPENSE, i) }
            income.forEachIndexed { i, n -> insertCategory(db, n, BookingKind.INCOME, i) }
        }

        private fun insertCategory(db: SupportSQLiteDatabase, name: String, kind: String, order: Int) {
            db.execSQL(
                "INSERT INTO categories (name, kind, sortOrder, archived) VALUES (?, ?, ?, 0)",
                arrayOf<Any>(name, kind, order),
            )
        }
    }
}
