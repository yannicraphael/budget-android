package ch.privat.budget

import android.app.Application
import ch.privat.budget.data.AppDatabase

class BudgetApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
}
