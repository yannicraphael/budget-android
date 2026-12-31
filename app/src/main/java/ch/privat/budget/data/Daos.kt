package ch.privat.budget.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<Account>>

    // Lohnkonto zuerst, nie das Sparkonto oder Bitpanda
    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY (type IN ('SAVINGS', 'BITPANDA')), sortOrder, id LIMIT 1")
    suspend fun first(): Account?

    @Query("SELECT * FROM accounts ORDER BY id")
    suspend fun all(): List<Account>

    @Insert
    suspend fun insertAll(items: List<Account>)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()

    @Query("UPDATE accounts SET openingBalance = :rappen WHERE id = :id")
    suspend fun setOpeningBalance(id: Long, rappen: Long)

    @Insert
    suspend fun insert(a: Account): Long
}

@Dao
interface TransferDao {
    @Query("SELECT * FROM transfers ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<Transfer>>

    @Query("SELECT * FROM transfers ORDER BY id")
    suspend fun all(): List<Transfer>

    @Query("SELECT * FROM transfers WHERE id = :id")
    suspend fun get(id: Long): Transfer?

    @Insert
    suspend fun insert(t: Transfer): Long

    @Update
    suspend fun update(t: Transfer)

    @Query("DELETE FROM transfers WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun insertAll(items: List<Transfer>)

    @Query("DELETE FROM transfers")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY kind, sortOrder, id")
    fun observeAll(): Flow<List<Category>>

    @Query("SELECT * FROM categories ORDER BY kind, archived, sortOrder, id")
    fun observeAllIncludingHidden(): Flow<List<Category>>

    @Query("SELECT * FROM categories ORDER BY id")
    suspend fun all(): List<Category>

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM categories WHERE kind = :kind")
    suspend fun maxSortOrder(kind: String): Int

    @Insert
    suspend fun insert(c: Category): Long

    @Update
    suspend fun update(c: Category)

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun get(id: Long): Category?

    @Insert
    suspend fun insertAll(items: List<Category>)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface BookingDao {
    @Query(
        """
        SELECT b.id, b.accountId, b.categoryId, b.kind, b.amount, b.date, b.note, c.name AS categoryName,
            b.sharePct, b.shareAmount, b.refundCategoryId, COALESCE(c.isRefund, 0) AS categoryRefund, b.goalId, b.goalAmount, b.currency, b.foreignAmount, b.fixedId, b.fixedMonth, b.createdAt
        FROM bookings b LEFT JOIN categories c ON c.id = b.categoryId
        ORDER BY b.date DESC, b.id DESC
        """
    )
    fun observeAll(): Flow<List<BookingWithCategory>>

    @Query("SELECT * FROM bookings ORDER BY id")
    suspend fun all(): List<Booking>

    @Insert
    suspend fun insertAll(items: List<Booking>)

    @Query("DELETE FROM bookings")
    suspend fun deleteAll()

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun get(id: Long): Booking?

    @Insert
    suspend fun insert(booking: Booking): Long

    @Update
    suspend fun update(booking: Booking)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface RepaymentDao {
    @Query("SELECT * FROM repayments ORDER BY id")
    fun observeAll(): Flow<List<Repayment>>

    @Query("SELECT * FROM repayments ORDER BY id")
    suspend fun all(): List<Repayment>

    @Insert
    suspend fun insertAll(items: List<Repayment>)

    @Query("DELETE FROM repayments WHERE refundBookingId = :id")
    suspend fun deleteForRefund(id: Long)

    @Query("DELETE FROM repayments WHERE expenseBookingId = :id")
    suspend fun deleteForExpense(id: Long)

    @Query("DELETE FROM repayments")
    suspend fun deleteAll()
}

@Dao
interface BtcDao {
    @Query("SELECT * FROM btc_purchases ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<BtcPurchase>>

    @Query("SELECT * FROM btc_purchases WHERE id = :id")
    suspend fun get(id: Long): BtcPurchase?

    @Insert
    suspend fun insert(p: BtcPurchase): Long

    @Update
    suspend fun update(p: BtcPurchase)

    @Query("SELECT * FROM btc_purchases ORDER BY id")
    suspend fun all(): List<BtcPurchase>

    @Insert
    suspend fun insertAll(items: List<BtcPurchase>)

    @Query("DELETE FROM btc_purchases")
    suspend fun deleteAll()

    @Query("SELECT * FROM btc_purchases WHERE isOpening = 1 LIMIT 1")
    suspend fun opening(): BtcPurchase?

    @Query("DELETE FROM btc_purchases WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface BtcMonthPriceDao {
    @Query("SELECT * FROM btc_month_prices ORDER BY month")
    fun observeAll(): Flow<List<BtcMonthPrice>>

    @Query("SELECT * FROM btc_month_prices ORDER BY month")
    suspend fun all(): List<BtcMonthPrice>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(p: BtcMonthPrice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BtcMonthPrice>)

    @Query("DELETE FROM btc_month_prices")
    suspend fun deleteAll()
}

@Dao
interface FixedCostDao {
    @Query("SELECT * FROM fixed_costs ORDER BY amount / intervalMonths DESC, id")
    fun observeAll(): Flow<List<FixedCost>>

    @Query("SELECT * FROM fixed_costs ORDER BY id")
    suspend fun all(): List<FixedCost>

    @Insert
    suspend fun insert(f: FixedCost): Long

    @Update
    suspend fun update(f: FixedCost)

    @androidx.room.Delete
    suspend fun delete(f: FixedCost)

    @Insert
    suspend fun insertAll(items: List<FixedCost>)

    @Query("DELETE FROM fixed_costs")
    suspend fun deleteAll()
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    fun observeAll(): Flow<List<Setting>>

    @Query("SELECT * FROM settings")
    suspend fun all(): List<Setting>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(s: Setting)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Setting>)

    @Query("DELETE FROM settings")
    suspend fun deleteAll()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<SavingsGoal>>

    @Query("SELECT * FROM savings_goals ORDER BY id")
    suspend fun all(): List<SavingsGoal>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun get(id: Long): SavingsGoal?

    @Insert
    suspend fun insert(g: SavingsGoal): Long

    @Update
    suspend fun update(g: SavingsGoal)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun insertAll(items: List<SavingsGoal>)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites ORDER BY id")
    suspend fun all(): List<Favorite>

    @Insert
    suspend fun insert(f: Favorite): Long

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun insertAll(items: List<Favorite>)

    @Query("DELETE FROM favorites")
    suspend fun deleteAll()
}
