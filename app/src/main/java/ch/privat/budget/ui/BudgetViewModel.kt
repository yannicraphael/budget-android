package ch.privat.budget.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import ch.privat.budget.BudgetApplication
import ch.privat.budget.BuildConfig
import ch.privat.budget.data.Backup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.asStateFlow
import ch.privat.budget.data.Account
import ch.privat.budget.data.Booking
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.BtcPurchase
import ch.privat.budget.data.Category
import ch.privat.budget.data.PriceService
import ch.privat.budget.data.FixedCost
import ch.privat.budget.data.Setting
import ch.privat.budget.data.SettingKeys
import ch.privat.budget.util.Projection
import ch.privat.budget.util.Recurring
import java.time.DayOfWeek
import ch.privat.budget.util.Btc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

object EntryType {
    const val EXPENSE = BookingKind.EXPENSE
    const val INCOME = BookingKind.INCOME
    const val BTC = "BTC"
}

/** Eine Zeile in der Buchungsliste: normale Buchung oder Bitcoin-Kauf */
data class Entry(
    val id: Long,
    val type: String,
    val amount: Long,
    val date: Long,
    val title: String,
    val note: String,
    val sats: Long = 0,
    val categoryId: Long? = null,
) {
    val signed: Long get() = if (type == EntryType.INCOME) amount else -amount
}

data class MonthSummary(val income: Long = 0, val expenses: Long = 0, val btc: Long = 0) {
    val saved: Long get() = income - expenses
}

data class PriceState(
    val price: PriceService.Price? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
)

data class UiState(
    val loaded: Boolean = false,
    val account: Account? = null,
    val balance: Long = 0,
    val thisMonth: MonthSummary = MonthSummary(),
    val entries: List<Entry> = emptyList(),
    /** Nur sichtbare Kategorien (zum Erfassen) */
    val categories: List<Category> = emptyList(),
    /** Alle Kategorien inkl. ausgeblendete (zum Verwalten) */
    val allCategories: List<Category> = emptyList(),
    val btcSats: Long = 0,
    val btcInvested: Long = 0,
    val btcCount: Int = 0,
    val lastBtcAmount: Long? = null,
    val btcOpening: BtcPurchase? = null,
    val price: PriceState = PriceState(),
) {
    /** Wert des Bitcoin-Bestands in Rappen, null wenn noch nie ein Kurs geladen wurde */
    val btcValue: Long? get() = price.price?.let { Btc.valueRappen(btcSats, it.rappenPerBtc) }
    val netWorth: Long get() = balance + (btcValue ?: btcInvested)
}

enum class DueKind { SALARY, SALARY13, FIXED, BTC }

/** Eine fällige Buchung aus einem Dauerauftrag. type = EXPENSE, INCOME oder BTC. */
data class DueItem(
    val kind: DueKind,
    val title: String,
    val amount: Long,
    val date: LocalDate,
    val type: String,
    val categoryId: Long?,
    val fixedCostId: Long? = null,
) {
    val key: String get() = "$kind-$fixedCostId-${date.toEpochDay()}"
}

/** Alles, was die Sparprojektion braucht (Eingaben + Ergebnis). */
data class PlanState(
    val salary: Long? = null,
    val salary13: Boolean = false,
    /** Lohntag für die Erinnerung (null = keine) */
    val salaryDay: Int? = null,
    val fixedCosts: List<FixedCost> = emptyList(),
    val fixedPerMonth: Long = 0,
    /** Eigener Wert für übrige Ausgaben (null = Durchschnitt verwenden) */
    val variableOverride: Long? = null,
    /** Durchschnitt der letzten abgeschlossenen Monate ohne Fixkosten-Kategorien (null = noch kein Monat abgeschlossen) */
    val variableAverage: Long? = null,
    /** Ersatz, solange es keinen Durchschnitt gibt: Summe der Budgets oder Hochrechnung des laufenden Monats */
    val variableEstimate: Long? = null,
    val variableEstimateFromBudgets: Boolean = false,
    val btcPerMonth: Long = 0,
    val btcWeekly: Long? = null,
    val points: List<Projection.Point> = emptyList(),
    val savedPerMonth: Long = 0,
) {
    val variable: Long get() = variableOverride ?: variableAverage ?: variableEstimate ?: 0
    /** Mindestens eine Fixkost ohne Kategorie: Gefahr der Doppelzählung */
    val fixedWithoutCategory: Boolean get() = fixedCosts.any { it.categoryId == null }
    val ready: Boolean get() = salary != null && salary > 0
}

class BudgetViewModel(app: Application) : AndroidViewModel(app) {
    private val application = app as BudgetApplication
    private val db = application.database
    private val prices = application.prices
    private val priceState = MutableStateFlow(PriceState(price = prices.cached()))

    /** Monatskurse für die Vermögenskurve */
    val monthPrices: StateFlow<Map<YearMonth, Long>> = db.btcMonthPrices().observeAll()
        .map { list -> list.associate { YearMonth.parse(it.month) to it.rappenPerBtc } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val state: StateFlow<UiState> = combine(
        db.accounts().observeAll(),
        db.bookings().observeAll(),
        db.categories().observeAllIncludingHidden(),
        db.btc().observeAll(),
        priceState,
    ) { accounts, bookings, categories, btc, price ->
        val account = accounts.firstOrNull()
        val own = bookings.filter { it.accountId == account?.id }
        val ownBtc = btc.filter { it.accountId == account?.id && !it.isOpening }
        val entries = (
            own.map { Entry(it.id, it.kind, it.amount, it.date, it.categoryName ?: if (it.kind == BookingKind.INCOME) "Einnahme" else "Ausgabe", it.note, categoryId = it.categoryId) } +
                ownBtc.map { Entry(it.id, EntryType.BTC, it.chfAmount, it.date, "Bitcoin-Kauf", it.note, it.sats) }
            ).sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id })
        val month = YearMonth.now()
        val inMonth = entries.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month }
        UiState(
            loaded = true,
            account = account,
            balance = (account?.openingBalance ?: 0) + entries.sumOf { it.signed },
            thisMonth = MonthSummary(
                income = inMonth.filter { it.type == EntryType.INCOME }.sumOf { it.amount },
                expenses = inMonth.filter { it.type == EntryType.EXPENSE }.sumOf { it.amount },
                btc = inMonth.filter { it.type == EntryType.BTC }.sumOf { it.amount },
            ),
            entries = entries,
            categories = categories.filter { !it.archived },
            allCategories = categories,
            btcSats = btc.sumOf { it.sats },
            btcInvested = btc.sumOf { it.chfAmount },
            btcCount = btc.size,
            lastBtcAmount = btc.firstOrNull { !it.isOpening }?.chfAmount,
            btcOpening = btc.firstOrNull { it.isOpening },
            price = price,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    // ---------- Sparprojektion ----------

    val plan: StateFlow<PlanState> = combine(
        state,
        db.fixedCosts().observeAll(),
        db.settings().observeAll(),
    ) { st, fixed, settings ->
        val map = settings.associate { it.key to it.value }
        val salary = map[SettingKeys.SALARY]?.toLongOrNull()
        val salary13 = map[SettingKeys.SALARY_13] == "1"
        val override = map[SettingKeys.VARIABLE]?.toLongOrNull()
        val fixedCats = fixed.mapNotNull { it.categoryId }.toSet()
        val now = YearMonth.now()
        val expenses = st.entries.filter { it.type == EntryType.EXPENSE && it.categoryId !in fixedCats }
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
            .mapValues { (_, l) -> l.sumOf { it.amount } }
        val first = st.entries.minOfOrNull { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
        val avg = Projection.averageVariable(expenses, first, now)
        // Noch kein ganzer Monat erfasst: Budgets (ohne Fixkosten-Kategorien), sonst laufenden Monat hochrechnen
        val budgets = st.categories.filter { it.kind == BookingKind.EXPENSE && it.id !in fixedCats }.sumOf { it.monthlyBudget ?: 0 }
        val today = LocalDate.now()
        val estimate = if (avg != null) null else budgets.takeIf { it > 0 }
            ?: Projection.extrapolateMonth(expenses[now] ?: 0, today.dayOfMonth, today.lengthOfMonth())
        val weekly = st.lastBtcAmount
        val btcPerMonth = weekly?.let { Projection.weeklyToMonthly(it) } ?: 0
        val fixedPerMonth = fixed.sumOf { it.perMonth }
        val base = PlanState(
            salary = salary, salary13 = salary13, salaryDay = map[SettingKeys.SALARY_DAY]?.toIntOrNull(), fixedCosts = fixed, fixedPerMonth = fixedPerMonth,
            variableOverride = override, variableAverage = avg,
            variableEstimate = estimate, variableEstimateFromBudgets = avg == null && budgets > 0, btcPerMonth = btcPerMonth, btcWeekly = weekly,
        )
        if (!base.ready) return@combine base
        val input = Projection.Input(
            start = now, cash = st.balance, btcValue = st.btcValue ?: st.btcInvested,
            salary = salary ?: 0, salary13 = salary13, fixedPerMonth = fixedPerMonth,
            variablePerMonth = base.variable, btcPerMonth = btcPerMonth,
        )
        base.copy(points = Projection.run(input), savedPerMonth = Projection.savedPerMonth(input))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanState())

    /** day = Lohntag für die Erinnerung (null = keine Erinnerung) */
    fun setSalary(rappen: Long?, thirteenth: Boolean, day: Int?) {
        viewModelScope.launch {
            db.settings().put(Setting(SettingKeys.SALARY, (rappen ?: 0).toString()))
            db.settings().put(Setting(SettingKeys.SALARY_13, if (thirteenth) "1" else "0"))
            val old = db.settings().all().firstOrNull { it.key == SettingKeys.SALARY_DAY }?.value?.toIntOrNull()
            db.settings().put(Setting(SettingKeys.SALARY_DAY, day?.toString() ?: ""))
            if (day != null && day != old) {
                // Lohn dieses Monats schon vorbei? Dann ist er vermutlich schon erfasst: erst ab nächstem Monat erinnern.
                val month = YearMonth.now()
                if (!Recurring.salaryDate(month, day).isAfter(LocalDate.now())) {
                    db.settings().put(Setting(SettingKeys.SALARY_DONE, month.toString()))
                    if (month.monthValue == 12) db.settings().put(Setting(SettingKeys.SALARY13_DONE, month.year.toString()))
                }
            }
        }
    }

    /** Wöchentliche Bitcoin-Erinnerung: weekday 1 = Montag … 7 = Sonntag, null = aus */
    fun setBtcReminder(weekday: Int?) {
        viewModelScope.launch {
            db.settings().put(Setting(SettingKeys.BTC_WEEKDAY, weekday?.toString() ?: ""))
            if (weekday != null) {
                // Ab dem nächsten Kauftag erinnern, nicht rückwirkend
                val last = Recurring.lastWeekday(LocalDate.now(), DayOfWeek.of(weekday))
                db.settings().put(Setting(SettingKeys.BTC_DONE, last.toEpochDay().toString()))
            }
        }
    }

    // ---------- Daueraufträge: fällige Buchungen ----------

    private val today = MutableStateFlow(LocalDate.now())
    /** Beim Öffnen der App aufrufen, damit Fälligkeiten auch über Mitternacht stimmen. */
    fun refreshToday() { today.value = LocalDate.now() }

    val settingsMap: StateFlow<Map<String, String>> = db.settings().observeAll()
        .map { l -> l.associate { it.key to it.value } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val due: StateFlow<List<DueItem>> = combine(settingsMap, db.fixedCosts().observeAll(), state, today) { set, fixed, st, now ->
        val items = mutableListOf<DueItem>()
        val salary = set[SettingKeys.SALARY]?.toLongOrNull()?.takeIf { it > 0 }
        val salaryDay = set[SettingKeys.SALARY_DAY]?.toIntOrNull()
        val lohnCat = st.allCategories.firstOrNull { it.kind == BookingKind.INCOME && it.name == "Lohn" }?.id
        if (salary != null && salaryDay != null) {
            val month = YearMonth.from(now)
            val date = Recurring.salaryDate(month, salaryDay)
            if (!date.isAfter(now) && set[SettingKeys.SALARY_DONE] != month.toString()) {
                items += DueItem(DueKind.SALARY, "Lohn", salary, date, BookingKind.INCOME, lohnCat)
            }
            if (month.monthValue == 12 && set[SettingKeys.SALARY_13] == "1" && !date.isAfter(now) &&
                set[SettingKeys.SALARY13_DONE] != month.year.toString()
            ) {
                val bonusCat = st.allCategories.firstOrNull { it.kind == BookingKind.INCOME && it.name.startsWith("Bonus") }?.id ?: lohnCat
                items += DueItem(DueKind.SALARY13, "13. Monatslohn", salary, date, BookingKind.INCOME, bonusCat)
            }
        }
        fixed.forEach { f ->
            val d = f.nextDue?.let { LocalDate.ofEpochDay(it) }
            if (d != null && f.dueDay != null && !d.isAfter(now)) {
                items += DueItem(DueKind.FIXED, f.name, f.amount, d, BookingKind.EXPENSE, f.categoryId, fixedCostId = f.id)
            }
        }
        val weekday = set[SettingKeys.BTC_WEEKDAY]?.toIntOrNull()
        if (weekday != null) {
            val last = Recurring.lastWeekday(now, DayOfWeek.of(weekday))
            val done = set[SettingKeys.BTC_DONE]?.toLongOrNull() ?: Long.MIN_VALUE
            if (last.toEpochDay() > done) {
                items += DueItem(DueKind.BTC, "Bitcoin-Kauf", st.lastBtcAmount ?: 0, last, EntryType.BTC, null)
            }
        }
        items.sortedBy { it.date }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Fällige Buchung als erledigt markieren, mit (book = true) oder ohne Buchung. */
    fun handleDue(item: DueItem, book: Boolean) {
        viewModelScope.launch {
            when (item.kind) {
                DueKind.SALARY -> db.settings().put(Setting(SettingKeys.SALARY_DONE, YearMonth.from(item.date).toString()))
                DueKind.SALARY13 -> db.settings().put(Setting(SettingKeys.SALARY13_DONE, item.date.year.toString()))
                DueKind.BTC -> db.settings().put(Setting(SettingKeys.BTC_DONE, item.date.toEpochDay().toString()))
                DueKind.FIXED -> {
                    val f = db.fixedCosts().all().firstOrNull { it.id == item.fixedCostId }
                    if (f?.dueDay != null) {
                        val next = Recurring.nextDue(item.date, f.dueDay, f.intervalMonths)
                        db.fixedCosts().update(f.copy(nextDue = next.toEpochDay()))
                    }
                }
            }
            if (book && item.type != EntryType.BTC) {
                val accountId = accountId() ?: return@launch
                db.bookings().insert(
                    Booking(
                        accountId = accountId, categoryId = item.categoryId, kind = item.type, amount = item.amount,
                        date = item.date.toEpochDay(), note = if (item.kind == DueKind.FIXED) item.title else "",
                    )
                )
            }
        }
    }

    /** Vorbelegung für das Erfassen-Formular ("Ändern" bei einer fälligen Buchung) */
    var prefill: DueItem? = null

    /** null = Durchschnitt aus den Buchungen verwenden */
    fun setVariableOverride(rappen: Long?) {
        viewModelScope.launch { db.settings().put(Setting(SettingKeys.VARIABLE, rappen?.toString() ?: "")) }
    }

    /** nextDue = nächste Zahlung als Dauerauftrag (null = keine Erinnerung) */
    fun saveFixedCost(id: Long?, name: String, amount: Long, intervalMonths: Int, categoryId: Long?, nextDue: LocalDate?) {
        viewModelScope.launch {
            val n = name.trim()
            if (n.isEmpty() || amount <= 0) return@launch
            val f = FixedCost(
                id = id ?: 0, name = n, amount = amount, intervalMonths = intervalMonths, categoryId = categoryId,
                dueDay = nextDue?.dayOfMonth, nextDue = nextDue?.toEpochDay(),
            )
            if (id == null) db.fixedCosts().insert(f) else db.fixedCosts().update(f)
        }
    }

    fun deleteFixedCost(f: FixedCost) {
        viewModelScope.launch { db.fixedCosts().delete(f) }
    }

    // ---------- Beträge verbergen ----------

    private val uiPrefs = app.getSharedPreferences("ui", android.content.Context.MODE_PRIVATE)
    private val _hideAmounts = MutableStateFlow(uiPrefs.getBoolean("hideAmounts", false))
    val hideAmounts: StateFlow<Boolean> = _hideAmounts.asStateFlow()
    fun toggleHideAmounts() {
        val v = !_hideAmounts.value
        uiPrefs.edit().putBoolean("hideAmounts", v).apply()
        _hideAmounts.value = v
    }

    // ---------- Datensicherung ----------

    sealed interface BackupResult {
        data class Exported(val at: Long) : BackupResult
        data class Imported(val summary: Backup.Summary) : BackupResult
        data class Failed(val message: String) : BackupResult
    }

    private val backupPrefs = app.getSharedPreferences("backup", android.content.Context.MODE_PRIVATE)
    private val _lastBackup = MutableStateFlow(backupPrefs.getLong("lastExport", 0L).takeIf { it > 0 })
    val lastBackup: StateFlow<Long?> = _lastBackup.asStateFlow()
    private val _backupResult = MutableStateFlow<BackupResult?>(null)
    val backupResult: StateFlow<BackupResult?> = _backupResult.asStateFlow()
    fun clearBackupResult() { _backupResult.value = null }

    fun exportTo(uri: Uri) {
        viewModelScope.launch {
            _backupResult.value = try {
                val json = Backup.export(db, BuildConfig.VERSION_NAME)
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri, "wt")?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                        ?: error("Datei konnte nicht geöffnet werden")
                }
                val now = System.currentTimeMillis()
                backupPrefs.edit().putLong("lastExport", now).apply()
                _lastBackup.value = now
                BackupResult.Exported(now)
            } catch (e: Exception) {
                BackupResult.Failed("Speichern fehlgeschlagen: " + (e.message ?: "unbekannter Fehler"))
            }
        }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch {
            _backupResult.value = try {
                val text = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                        ?: error("Datei konnte nicht geöffnet werden")
                }
                BackupResult.Imported(Backup.import(db, text))
            } catch (e: Backup.InvalidBackup) {
                BackupResult.Failed(e.message ?: "Ungültige Datei")
            } catch (e: Exception) {
                BackupResult.Failed("Einlesen fehlgeschlagen: " + (e.message ?: "unbekannter Fehler"))
            }
        }
    }

    /** Kurs holen. Ohne force nur, wenn der letzte Kurs älter als 5 Minuten ist. */
    fun refreshPrice(force: Boolean = false) {
        val current = priceState.value
        if (current.loading) return
        val age = System.currentTimeMillis() - (current.price?.fetchedAt ?: 0)
        if (!force && age < 5 * 60_000) return
        priceState.update { it.copy(loading = true, failed = false) }
        viewModelScope.launch {
            val fresh = prices.fetch()
            if (fresh != null) {
                // Monatskurs für die Vermögenskurve merken (überschreibt bis Monatsende)
                db.btcMonthPrices().upsert(
                    ch.privat.budget.data.BtcMonthPrice(YearMonth.now().toString(), fresh.rappenPerBtc, fresh.fetchedAt)
                )
            }
            priceState.update { PriceState(price = fresh ?: it.price, loading = false, failed = fresh == null) }
        }
    }

    fun setOpeningBalance(rappen: Long) {
        val acc = state.value.account ?: return
        viewModelScope.launch { db.accounts().setOpeningBalance(acc.id, rappen) }
    }

    suspend fun loadBooking(id: Long): Booking? = db.bookings().get(id)
    suspend fun loadBtc(id: Long): BtcPurchase? = db.btc().get(id)

    private suspend fun accountId(): Long? = state.value.account?.id ?: db.accounts().first()?.id

    fun saveBooking(id: Long?, kind: String, amount: Long, date: LocalDate, categoryId: Long?, note: String) {
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            if (id == null) {
                db.bookings().insert(
                    Booking(accountId = accountId, categoryId = categoryId, kind = kind, amount = amount, date = date.toEpochDay(), note = note.trim())
                )
            } else {
                val old = db.bookings().get(id) ?: return@launch
                db.bookings().update(
                    old.copy(categoryId = categoryId, kind = kind, amount = amount, date = date.toEpochDay(), note = note.trim())
                )
            }
        }
    }

    fun deleteBooking(id: Long) {
        viewModelScope.launch { db.bookings().delete(id) }
    }

    fun saveBtc(id: Long?, chf: Long, sats: Long, date: LocalDate, note: String) {
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            if (id == null) {
                db.btc().insert(BtcPurchase(accountId = accountId, chfAmount = chf, sats = sats, date = date.toEpochDay(), note = note.trim()))
            } else {
                val old = db.btc().get(id) ?: return@launch
                db.btc().update(old.copy(chfAmount = chf, sats = sats, date = date.toEpochDay(), note = note.trim()))
            }
        }
    }

    /** Startbestand setzen/ändern. sats <= 0 entfernt ihn. */
    fun saveBtcOpening(sats: Long, chf: Long) {
        viewModelScope.launch {
            val accountId = accountId() ?: return@launch
            val old = db.btc().opening()
            when {
                sats <= 0 -> old?.let { db.btc().delete(it.id) }
                old == null -> db.btc().insert(
                    BtcPurchase(accountId = accountId, chfAmount = chf, sats = sats, date = LocalDate.now().toEpochDay(), note = "Startbestand", isOpening = true)
                )
                else -> db.btc().update(old.copy(chfAmount = chf, sats = sats))
            }
        }
    }

    // ---------- Kategorien und Budgets ----------

    fun saveCategory(id: Long?, name: String, kind: String, budget: Long?) {
        viewModelScope.launch {
            val n = name.trim()
            if (n.isEmpty()) return@launch
            val b = if (kind == BookingKind.EXPENSE) budget?.takeIf { it > 0 } else null
            if (id == null) {
                db.categories().insert(Category(name = n, kind = kind, sortOrder = db.categories().maxSortOrder(kind) + 1, monthlyBudget = b))
            } else {
                val old = db.categories().get(id) ?: return@launch
                db.categories().update(old.copy(name = n, monthlyBudget = b))
            }
        }
    }

    fun setCategoryHidden(id: Long, hidden: Boolean) {
        viewModelScope.launch {
            val old = db.categories().get(id) ?: return@launch
            db.categories().update(old.copy(archived = hidden))
        }
    }

    fun deleteBtc(id: Long) {
        viewModelScope.launch { db.btc().delete(id) }
    }
}
