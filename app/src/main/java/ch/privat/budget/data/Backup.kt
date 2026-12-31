package ch.privat.budget.data

import ch.privat.budget.util.tr
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

/**
 * Datensicherung als JSON-Datei. Enthält alle Konten, Kategorien, Buchungen, Bitcoin-Käufe, Fixkosten und Einstellungen.
 * Das Format ist bewusst einfach lesbar und versioniert ("format"), damit auch ältere
 * Sicherungen in neueren App-Versionen eingelesen werden können.
 */
object Backup {
    /**
     * Steigt mit jeder Änderung, die eine ältere App falsch lesen würde (neue Tabelle oder Spalte, neue Bedeutung): sie weist die Datei
     * dann ab, statt still etwas wegzulassen (FM-27Q1-195). Ältere Formate liest die App immer. 2 = Stand der DB-Version 22, 3 = Anteil 0 % bei Fixkosten.
     */
    const val FORMAT = 4

    /** [skipped] = unlesbare Einträge, die weggelassen sind (Betrag 0 oder darunter, unbekannte Art, unmögliches Datum) */
    data class Summary(val bookings: Int, val btc: Int, val categories: Int, val skipped: Int = 0, val fixedCosts: Int = 0, val goals: Int = 0, val transfers: Int = 0)

    class InvalidBackup(message: String) : Exception(message)

    suspend fun export(db: AppDatabase, appVersion: String): String {
        val root = JSONObject()
        root.put("app", "SpendSense")
        root.put("format", FORMAT)
        root.put("appVersion", appVersion)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("accounts", JSONArray(db.accounts().all().map {
            JSONObject().put("id", it.id).put("name", it.name).put("type", it.type)
                .put("openingBalance", it.openingBalance).put("sortOrder", it.sortOrder).put("archived", it.archived)
        }))
        root.put("categories", JSONArray(db.categories().all().map {
            JSONObject().put("id", it.id).put("name", it.name).put("kind", it.kind)
                .put("sortOrder", it.sortOrder).put("archived", it.archived)
                .put("monthlyBudget", it.monthlyBudget ?: JSONObject.NULL)
                .put("budgetYearly", it.budgetYearly)
                .put("icon", it.icon ?: JSONObject.NULL)
                .put("isRefund", it.isRefund)
                .put("budgetExpected", it.budgetExpected ?: JSONObject.NULL)
                .put("budgetEarlier", it.budgetEarlier ?: JSONObject.NULL)
        }))
        root.put("bookings", JSONArray(db.bookings().all().map {
            JSONObject().put("id", it.id).put("accountId", it.accountId).put("categoryId", it.categoryId ?: JSONObject.NULL)
                .put("kind", it.kind).put("amount", it.amount).put("date", it.date)
                .put("note", it.note).put("createdAt", it.createdAt)
                .put("sharePct", it.sharePct ?: JSONObject.NULL).put("shareAmount", it.shareAmount ?: JSONObject.NULL)
                .put("refundCategoryId", it.refundCategoryId ?: JSONObject.NULL)
                .put("goalId", it.goalId ?: JSONObject.NULL).put("goalAmount", it.goalAmount ?: JSONObject.NULL)
                .put("currency", it.currency ?: JSONObject.NULL).put("foreignAmount", it.foreignAmount ?: JSONObject.NULL)
                .put("fixedId", it.fixedId ?: JSONObject.NULL).put("fixedMonth", it.fixedMonth ?: JSONObject.NULL)
        }))
        // Ab DB-Version 16: Rückzahlungen zu geteilten Ausgaben
        root.put("repayments", JSONArray(db.repayments().all().map {
            JSONObject().put("id", it.id).put("refundBookingId", it.refundBookingId).put("expenseBookingId", it.expenseBookingId).put("amount", it.amount)
        }))
        root.put("btcPurchases", JSONArray(db.btc().all().map {
            JSONObject().put("id", it.id).put("accountId", it.accountId).put("chfAmount", it.chfAmount)
                .put("sats", it.sats).put("date", it.date).put("note", it.note)
                .put("createdAt", it.createdAt).put("isOpening", it.isOpening).put("isSale", it.isSale)
        }))
        root.put("btcMonthPrices", JSONArray(db.btcMonthPrices().all().map {
            JSONObject().put("month", it.month).put("rappenPerBtc", it.rappenPerBtc).put("recordedAt", it.recordedAt)
        }))
        root.put("fixedCosts", JSONArray(db.fixedCosts().all().map {
            JSONObject().put("id", it.id).put("name", it.name).put("amount", it.amount)
                .put("intervalMonths", it.intervalMonths).put("categoryId", it.categoryId ?: JSONObject.NULL)
                .put("dueDay", it.dueDay ?: JSONObject.NULL).put("nextDue", it.nextDue ?: JSONObject.NULL)
                .put("endMonth", it.endMonth ?: JSONObject.NULL).put("standingOrder", it.standingOrder).put("sharePct", it.sharePct).put("shareAmount", it.shareAmount ?: JSONObject.NULL).put("earlier", it.earlier ?: JSONObject.NULL)
        }))
        root.put("settings", JSONArray(db.settings().all().map { JSONObject().put("key", it.key).put("value", it.value) }))
        root.put("goals", JSONArray(db.goals().all().map {
            JSONObject().put("id", it.id).put("name", it.name).put("target", it.target).put("saved", it.saved)
                .put("targetMonth", it.targetMonth ?: JSONObject.NULL).put("sortOrder", it.sortOrder).put("createdAt", it.createdAt)
                .put("closedAt", it.closedAt ?: JSONObject.NULL)
        }))
        // Ab DB-Version 15: Überträge zwischen Lohn- und Sparkonto
        root.put("transfers", JSONArray(db.transfers().all().map {
            JSONObject().put("id", it.id).put("fromAccountId", it.fromAccountId).put("toAccountId", it.toAccountId)
                .put("amount", it.amount).put("date", it.date).put("note", it.note).put("createdAt", it.createdAt)
                .put("bookingId", it.bookingId ?: JSONObject.NULL)
        }))
        root.put("favorites", JSONArray(db.favorites().all().map {
            JSONObject().put("id", it.id).put("kind", it.kind).put("categoryId", it.categoryId ?: JSONObject.NULL)
                .put("amount", it.amount).put("note", it.note).put("sortOrder", it.sortOrder)
        }))
        return root.toString(2)
    }

    /** Liest die Sicherung und ersetzt ALLE aktuellen Daten. Bei Fehlern bleibt alles unverändert. */
    suspend fun import(db: AppDatabase, text: String): Summary {
        val root = try { JSONObject(text) } catch (e: Exception) { throw InvalidBackup(tr("Die Datei ist keine SpendSense-Sicherung.")) }
        if (root.optString("app") != "SpendSense") throw InvalidBackup(tr("Die Datei ist keine SpendSense-Sicherung."))
        if (root.optInt("format", 0) > FORMAT) throw InvalidBackup(tr("Diese Sicherung stammt aus einer neueren App-Version. Bitte zuerst SpendSense aktualisieren."))

        // Zuerst alles lesen und prüfen, erst dann die Datenbank anfassen
        val accounts = root.getJSONArray("accounts").objects().map {
            Account(
                id = it.getLong("id"), name = it.getString("name"), type = it.optString("type", AccountType.CHECKING),
                openingBalance = it.optLong("openingBalance", 0), sortOrder = it.optInt("sortOrder", 0),
                archived = it.optBoolean("archived", false),
            )
        }
        if (accounts.isEmpty()) throw InvalidBackup(tr("Die Sicherung enthält kein Konto."))
        val categories = root.optJSONArray("categories").objects().map {
            Category(
                id = it.getLong("id"), name = it.getString("name"), kind = it.getString("kind"),
                sortOrder = it.optInt("sortOrder", 0), archived = it.optBoolean("archived", false),
                monthlyBudget = if (!it.has("monthlyBudget") || it.isNull("monthlyBudget")) null else it.getLong("monthlyBudget"),
                budgetYearly = it.optBoolean("budgetYearly", false),
                budgetExpected = if (!it.has("budgetExpected") || it.isNull("budgetExpected")) null else it.getLong("budgetExpected"),
                budgetEarlier = if (!it.has("budgetEarlier") || it.isNull("budgetEarlier")) null else it.getString("budgetEarlier"),
                icon = if (it.isNull("icon")) null else it.optString("icon").ifEmpty { null },
                // Ältere Sicherungen: wie bisher am Namen erkannt
                isRefund = if (it.has("isRefund")) it.optBoolean("isRefund", false)
                    else it.getString("kind") == BookingKind.INCOME && ch.privat.budget.util.Refund.isRefundCategory(it.getString("name")),
            )
        }
        // Die App selbst schreibt nichts davon; eine beschädigte Datei darf sie aber nicht zum Absturz bringen (FM-27Q1-062 bis 064)
        val kinds = setOf(BookingKind.EXPENSE, BookingKind.INCOME)
        fun validDay(d: Long) = d in -36_500L..109_500L
        fun validMonth(m: String?): String? = m?.takeIf { runCatching { java.time.YearMonth.parse(it) }.isSuccess }
        var skipped = 0
        fun <T> List<T>.valid(ok: (T) -> Boolean): List<T> = filter(ok).also { skipped += size - it.size }
        val goalIds = root.optJSONArray("goals").objects().map { it.getLong("id") }.toSet()
        val fixedIds = root.optJSONArray("fixedCosts").objects().map { it.getLong("id") }.toSet()
        val accountIds = accounts.map { it.id }.toSet()
        val categoryIds = categories.map { it.id }.toSet()
        val bookings = root.optJSONArray("bookings").objects().map {
            Booking(
                id = it.getLong("id"), accountId = it.getLong("accountId"),
                categoryId = if (it.isNull("categoryId")) null else it.getLong("categoryId").takeIf { c -> c in categoryIds },
                kind = it.getString("kind"), amount = it.getLong("amount"), date = it.getLong("date"),
                note = it.optString("note", ""), createdAt = it.optLong("createdAt", System.currentTimeMillis()),
                sharePct = if (it.isNull("sharePct")) null else it.getInt("sharePct"),
                shareAmount = if (it.isNull("shareAmount")) null else it.getLong("shareAmount"),
                refundCategoryId = if (it.isNull("refundCategoryId")) null else it.getLong("refundCategoryId").takeIf { c -> c in categoryIds },
                // Ab DB-Version 18 (ältere Sicherungen haben die Felder nicht)
                // Gelöschtes Ziel: 0 statt der alten Nummer, sonst erbt sie auf einem neuen Handy das nächste neue Ziel (FM-27Q1-122).
                // 0 heisst weiter «aus einem Sparziel bezahlt». Bei einer gelöschten Fixkost erkennt die App die Zahlung wieder selbst.
                goalId = if (it.isNull("goalId")) null else it.getLong("goalId").takeIf { g -> g in goalIds } ?: 0,
                goalAmount = if (it.isNull("goalAmount")) null else it.getLong("goalAmount"),
                // Ab DB-Version 20
                currency = if (it.isNull("currency")) null else it.getString("currency"),
                foreignAmount = if (it.isNull("foreignAmount")) null else it.getLong("foreignAmount"),
                // Ab DB-Version 21
                fixedId = if (it.isNull("fixedId")) null else it.getLong("fixedId").takeIf { f -> f == 0L || f in fixedIds },
                fixedMonth = if (it.isNull("fixedMonth")) null else validMonth(it.getString("fixedMonth")),
            )
        }.valid { it.amount > 0 && it.kind in kinds && validDay(it.date) }
        // Ab DB-Version 16 (ältere Sicherungen haben keine Rückzahlungen)
        val bookingIds = bookings.map { it.id }.toSet()
        val repayments = root.optJSONArray("repayments").objects().map {
            Repayment(
                id = it.getLong("id"), refundBookingId = it.getLong("refundBookingId"), expenseBookingId = it.getLong("expenseBookingId"),
                amount = it.getLong("amount"),
            )
        }.filter { it.refundBookingId in bookingIds && it.expenseBookingId in bookingIds && it.amount > 0 }
        val btc = root.optJSONArray("btcPurchases").objects().map {
            BtcPurchase(
                id = it.getLong("id"), accountId = it.getLong("accountId"), chfAmount = it.getLong("chfAmount"),
                sats = it.getLong("sats"), date = it.getLong("date"), note = it.optString("note", ""),
                createdAt = it.optLong("createdAt", System.currentTimeMillis()), isOpening = it.optBoolean("isOpening", false),
                isSale = it.optBoolean("isSale", false),
            )
        }.valid { it.sats > 0 && it.chfAmount >= 0 && validDay(it.date) }
        val monthPrices = root.optJSONArray("btcMonthPrices").objects().map {
            BtcMonthPrice(month = it.getString("month"), rappenPerBtc = it.getLong("rappenPerBtc"), recordedAt = it.optLong("recordedAt", 0))
        }.filter { validMonth(it.month) != null && it.rappenPerBtc > 0 }
        // Ab Version 1.0.13 (ältere Sicherungen haben diese Felder nicht)
        val fixedCosts = root.optJSONArray("fixedCosts").objects().map {
            FixedCost(
                id = it.getLong("id"), name = it.getString("name"), amount = it.getLong("amount"),
                intervalMonths = it.optInt("intervalMonths", 1).coerceAtLeast(1),
                categoryId = if (!it.has("categoryId") || it.isNull("categoryId")) null else it.getLong("categoryId").takeIf { c -> c in categoryIds },
                dueDay = if (!it.has("dueDay") || it.isNull("dueDay")) null else it.getInt("dueDay"),
                nextDue = if (!it.has("nextDue") || it.isNull("nextDue")) null else it.getLong("nextDue"),
                endMonth = if (!it.has("endMonth") || it.isNull("endMonth")) null else validMonth(it.getString("endMonth")),
                standingOrder = it.optBoolean("standingOrder", false),
                sharePct = it.optInt("sharePct", 100),
                shareAmount = if (it.isNull("shareAmount")) null else it.optLong("shareAmount").takeIf { v -> v >= 0 },
                // Ab DB-Version 17 (ältere Sicherungen haben das Feld nicht)
                earlier = if (it.isNull("earlier")) null else it.getString("earlier"),
            )
        }.valid { it.amount > 0 && (it.nextDue == null || validDay(it.nextDue)) }
        val settings = root.optJSONArray("settings").objects().map { Setting(it.getString("key"), it.getString("value")) }
            .filter { s -> s.key != SettingKeys.BTC_WEEKDAY || s.value.isEmpty() || s.value.toIntOrNull() in 1..7 }
        // Ab Pull Request 9 (ältere Sicherungen haben sie nicht)
        val goals = root.optJSONArray("goals").objects().map {
            SavingsGoal(
                id = it.getLong("id"), name = it.getString("name"), target = it.getLong("target"), saved = it.optLong("saved", 0),
                targetMonth = if (!it.has("targetMonth") || it.isNull("targetMonth")) null else it.getString("targetMonth"),
                sortOrder = it.optInt("sortOrder", 0), createdAt = it.optLong("createdAt", System.currentTimeMillis()),
                closedAt = if (it.isNull("closedAt")) null else it.getLong("closedAt"),
            )
        }.valid { it.target > 0 }
        val favorites = root.optJSONArray("favorites").objects().map {
            Favorite(
                id = it.getLong("id"), kind = it.getString("kind"),
                categoryId = if (!it.has("categoryId") || it.isNull("categoryId")) null else it.getLong("categoryId").takeIf { c -> c in categoryIds },
                amount = it.getLong("amount"), note = it.optString("note", ""), sortOrder = it.optInt("sortOrder", 0),
            )
        }.valid { it.amount > 0 && it.kind in kinds }
        // Ab DB-Version 15 (ältere Sicherungen haben keine Überträge)
        val transfers = root.optJSONArray("transfers").objects().map {
            Transfer(
                id = it.getLong("id"), fromAccountId = it.getLong("fromAccountId"), toAccountId = it.getLong("toAccountId"),
                amount = it.getLong("amount"), date = it.getLong("date"), note = it.optString("note", ""),
                createdAt = it.optLong("createdAt", System.currentTimeMillis()),
                bookingId = if (it.isNull("bookingId")) null else it.getLong("bookingId").takeIf { b -> b in bookingIds },
            )
        }.valid { it.amount > 0 && validDay(it.date) }
        if (bookings.any { it.accountId !in accountIds } || btc.any { it.accountId !in accountIds } ||
            transfers.any { it.fromAccountId !in accountIds || it.toAccountId !in accountIds }) {
            throw InvalidBackup(tr("Die Sicherung ist beschädigt (Buchung ohne Konto)."))
        }

        db.withTransaction {
            db.favorites().deleteAll()
            db.transfers().deleteAll()
            db.goals().deleteAll()
            db.fixedCosts().deleteAll()
            db.settings().deleteAll()
            db.repayments().deleteAll()
            db.bookings().deleteAll()
            db.btc().deleteAll()
            db.categories().deleteAll()
            db.accounts().deleteAll()
            db.accounts().insertAll(accounts)
            db.categories().insertAll(categories)
            db.bookings().insertAll(bookings)
            db.repayments().insertAll(repayments)
            db.btc().insertAll(btc)
            db.btcMonthPrices().deleteAll()
            db.btcMonthPrices().insertAll(monthPrices)
            db.fixedCosts().insertAll(fixedCosts)
            db.settings().insertAll(settings)
            db.goals().insertAll(goals)
            db.favorites().insertAll(favorites)
            db.transfers().insertAll(transfers)
            // Ältere Sicherung: der Dauerauftrag an Bitpanda war noch kein Konto
            ch.privat.budget.util.BitpandaAccount.ensure(db)
        }
        return Summary(bookings = bookings.size, btc = btc.size, categories = categories.size, skipped = skipped, fixedCosts = fixedCosts.size, goals = goals.size, transfers = transfers.size)
    }

    private fun JSONArray?.objects(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }
}
