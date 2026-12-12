package ch.privat.budget

import android.app.Application
import ch.privat.budget.data.AppDatabase
import ch.privat.budget.data.PriceService

class BudgetApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val prices: PriceService by lazy { PriceService(this) }
}
