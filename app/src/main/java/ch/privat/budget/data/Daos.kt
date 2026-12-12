package ch.privat.budget.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY sortOrder, id LIMIT 1")
    suspend fun first(): Account?

    @Query("UPDATE accounts SET openingBalance = :rappen WHERE id = :id")
    suspend fun setOpeningBalance(id: Long, rappen: Long)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY kind, sortOrder, id")
    fun observeAll(): Flow<List<Category>>
}

@Dao
interface BookingDao {
    @Query(
        """
        SELECT b.id, b.accountId, b.categoryId, b.kind, b.amount, b.date, b.note, c.name AS categoryName
        FROM bookings b LEFT JOIN categories c ON c.id = b.categoryId
        ORDER BY b.date DESC, b.id DESC
        """
    )
    fun observeAll(): Flow<List<BookingWithCategory>>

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
interface BtcDao {
    @Query("SELECT * FROM btc_purchases ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<BtcPurchase>>

    @Query("SELECT * FROM btc_purchases WHERE id = :id")
    suspend fun get(id: Long): BtcPurchase?

    @Insert
    suspend fun insert(p: BtcPurchase): Long

    @Update
    suspend fun update(p: BtcPurchase)

    @Query("SELECT * FROM btc_purchases WHERE isOpening = 1 LIMIT 1")
    suspend fun opening(): BtcPurchase?

    @Query("DELETE FROM btc_purchases WHERE id = :id")
    suspend fun delete(id: Long)
}
