package ch.privat.budget.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Account::class, Category::class, Booking::class, BtcPurchase::class, BtcMonthPrice::class, FixedCost::class, Setting::class, SavingsGoal::class, Favorite::class, Transfer::class, Repayment::class],
    version = 22,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accounts(): AccountDao
    abstract fun categories(): CategoryDao
    abstract fun bookings(): BookingDao
    abstract fun btc(): BtcDao
    abstract fun btcMonthPrices(): BtcMonthPriceDao
    abstract fun fixedCosts(): FixedCostDao
    abstract fun settings(): SettingDao
    abstract fun goals(): SavingsGoalDao
    abstract fun favorites(): FavoriteDao
    abstract fun transfers(): TransferDao
    abstract fun repayments(): RepaymentDao

    companion object {
        // Neue Versionen: hier Migrationen ergänzen (MIGRATION_1_2 usw.). Nie Daten löschen.
        /** Version 1 -> 2: neue Tabelle für Bitcoin-Käufe. Bestehende Daten bleiben unverändert. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `btc_purchases` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`accountId` INTEGER NOT NULL, `chfAmount` INTEGER NOT NULL, `sats` INTEGER NOT NULL, " +
                        "`date` INTEGER NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_btc_purchases_accountId` ON `btc_purchases` (`accountId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_btc_purchases_date` ON `btc_purchases` (`date`)")
            }
        }

        /** Version 2 -> 3: Kennzeichen für Bitcoin-Startbestand. Bestehende Käufe gelten als normale Käufe. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `btc_purchases` ADD COLUMN `isOpening` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** Version 3 -> 4: Monatsbudget pro Kategorie (leer = kein Budget). */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `monthlyBudget` INTEGER")
            }
        }

        /** Version 4 -> 5: Bitcoin-Kurs pro Monat für die Vermögenskurve. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `btc_month_prices` (`month` TEXT NOT NULL, `rappenPerBtc` INTEGER NOT NULL, " +
                        "`recordedAt` INTEGER NOT NULL, PRIMARY KEY(`month`))"
                )
            }
        }

        /** Version 5 -> 6: Fixkosten und Einstellungen (Monatslohn) für die Sparprojektion. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `fixed_costs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `amount` INTEGER NOT NULL, `intervalMonths` INTEGER NOT NULL, `categoryId` INTEGER, " +
                        "FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_fixed_costs_categoryId` ON `fixed_costs` (`categoryId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `settings` (`key` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`key`))")
            }
        }

        /** Version 6 -> 7: Daueraufträge – Zahltag und nächste Fälligkeit bei Fixkosten (leer = keine Erinnerung). */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `dueDay` INTEGER")
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `nextDue` INTEGER")
            }
        }

        /** Version 7 -> 8: Fixkosten können befristet sein (z. B. Kredit bis August 2028). Leer = unbefristet wie bisher. */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `endMonth` TEXT")
            }
        }

        /** Version 8 -> 9: Bitcoin-Verkauf (F12), Sparziele (B27) und Favoriten (B30). Bestehende Käufe bleiben Käufe. */
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `btc_purchases` ADD COLUMN `isSale` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `savings_goals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, " +
                        "`target` INTEGER NOT NULL, `saved` INTEGER NOT NULL, `targetMonth` TEXT, `sortOrder` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorites` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `kind` TEXT NOT NULL, " +
                        "`categoryId` INTEGER, `amount` INTEGER NOT NULL, `note` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_favorites_categoryId` ON `favorites` (`categoryId`)")
            }
        }

        /** Zahlungsart der Fixkosten: Karte (0, bisheriges Verhalten) oder Dauerauftrag (1) */
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `standingOrder` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** Jahresbudget pro Kategorie (Yannics Wunsch): bestehende Budgets bleiben Monatsbudgets */
        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `budgetYearly` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** B53: Mein Anteil an geteilten Fixkosten (bisherige Fixkosten = 100 %) */
        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `sharePct` INTEGER NOT NULL DEFAULT 100")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `icon` TEXT")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `shareAmount` INTEGER")
            }
        }
        /** Version 14 -> 15: Überträge zwischen Konten (Sparkonto, Yannic 19.12.2026). Bestehende Daten bleiben unverändert. */
        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `transfers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fromAccountId` INTEGER NOT NULL, `toAccountId` INTEGER NOT NULL, `amount` INTEGER NOT NULL, " +
                        "`date` INTEGER NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`fromAccountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , " +
                        "FOREIGN KEY(`toAccountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_fromAccountId` ON `transfers` (`fromAccountId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_toAccountId` ON `transfers` (`toAccountId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_date` ON `transfers` (`date`)")
            }
        }
        /**
         * Version 15 -> 16: Mein Anteil bei einzelnen Zahlungen, Rückzahlungen dazu, Rückerstattung als Schalter der Einnahmekategorie.
         * Kategorien, die bisher am Namen erkannt wurden, bekommen den Schalter; bestehende Buchungen bleiben unverändert.
         */
        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `sharePct` INTEGER")
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `shareAmount` INTEGER")
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `refundCategoryId` INTEGER")
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `isRefund` INTEGER NOT NULL DEFAULT 0")
                val refund = mutableListOf<Long>()
                db.query("SELECT id, name FROM categories WHERE kind = 'INCOME'").use { c ->
                    while (c.moveToNext()) if (ch.privat.budget.util.Refund.isRefundCategory(c.getString(1))) refund += c.getLong(0)
                }
                refund.forEach { db.execSQL("UPDATE categories SET isRefund = 1 WHERE id = $it") }
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `repayments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`refundBookingId` INTEGER NOT NULL, `expenseBookingId` INTEGER NOT NULL, `amount` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`refundBookingId`) REFERENCES `bookings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                        "FOREIGN KEY(`expenseBookingId`) REFERENCES `bookings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_repayments_refundBookingId` ON `repayments` (`refundBookingId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_repayments_expenseBookingId` ON `repayments` (`expenseBookingId`)")
            }
        }
        /** Version 16 -> 17: neuer Betrag einer Fixkost ab einem Monat, frühere Beträge bleiben gespeichert */
        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `fixed_costs` ADD COLUMN `earlier` TEXT")
            }
        }
        /** Aus Sparziel bezahlen (Yannic 23.12.2026) */
        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `goalId` INTEGER")
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `goalAmount` INTEGER")
                db.execSQL("ALTER TABLE `savings_goals` ADD COLUMN `closedAt` INTEGER")
                db.execSQL("ALTER TABLE `transfers` ADD COLUMN `bookingId` INTEGER")
            }
        }
        /** «Rechne mit» pro Budget (Yannic 23.12.2026), null = ganzes Budget */
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `budgetExpected` INTEGER")
            }
        }
        /** Fremdwährung: Originalbetrag einer Buchung (Yannic 24.12.2026), null = CHF */
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `currency` TEXT")
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `foreignAmount` INTEGER")
            }
        }
        /** Buchung fest mit ihrer Fixkost verknüpft (Audit 7, Nr. 1). Alte Buchungen erkennt die App weiterhin selbst. */
        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `fixedId` INTEGER")
                db.execSQL("ALTER TABLE `bookings` ADD COLUMN `fixedMonth` TEXT")
            }
        }
        /** Budgets gelten «ab Monat», frühere Monate behalten das alte (Audit 7, Nr. 12) */
        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `budgetEarlier` TEXT")
            }
        }
        val MIGRATIONS = arrayOf<Migration>(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22)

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
                "INSERT INTO categories (name, kind, sortOrder, archived, isRefund) VALUES (?, ?, ?, 0, ?)",
                arrayOf<Any>(name, kind, order, if (kind == BookingKind.INCOME && ch.privat.budget.util.Refund.isRefundCategory(name)) 1 else 0),
            )
        }
    }
}
