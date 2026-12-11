package ch.privat.budget.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ch.privat.budget.BudgetApplication
import ch.privat.budget.data.Account
import ch.privat.budget.data.Booking
import ch.privat.budget.data.BookingKind
import ch.privat.budget.data.BookingWithCategory
import ch.privat.budget.data.Category
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class MonthSummary(val income: Long = 0, val expenses: Long = 0) {
    val saved: Long get() = income - expenses
}

data class UiState(
    val loaded: Boolean = false,
    val account: Account? = null,
    val balance: Long = 0,
    val thisMonth: MonthSummary = MonthSummary(),
    val bookings: List<BookingWithCategory> = emptyList(),
    val categories: List<Category> = emptyList(),
)

class BudgetViewModel(app: Application) : AndroidViewModel(app) {
    private val db = (app as BudgetApplication).database

    val state: StateFlow<UiState> = combine(
        db.accounts().observeAll(),
        db.bookings().observeAll(),
        db.categories().observeAll(),
    ) { accounts, bookings, categories ->
        val account = accounts.firstOrNull()
        val own = bookings.filter { it.accountId == account?.id }
        val month = YearMonth.now()
        val inMonth = own.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month }
        UiState(
            loaded = true,
            account = account,
            balance = (account?.openingBalance ?: 0) + own.sumOf { it.signed },
            thisMonth = MonthSummary(
                income = inMonth.filter { it.kind == BookingKind.INCOME }.sumOf { it.amount },
                expenses = inMonth.filter { it.kind == BookingKind.EXPENSE }.sumOf { it.amount },
            ),
            bookings = own,
            categories = categories,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    fun setOpeningBalance(rappen: Long) {
        val acc = state.value.account ?: return
        viewModelScope.launch { db.accounts().setOpeningBalance(acc.id, rappen) }
    }

    suspend fun loadBooking(id: Long): Booking? = db.bookings().get(id)

    fun saveBooking(id: Long?, kind: String, amount: Long, date: LocalDate, categoryId: Long?, note: String) {
        viewModelScope.launch {
            val accountId = state.value.account?.id ?: db.accounts().first()?.id ?: return@launch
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
}
