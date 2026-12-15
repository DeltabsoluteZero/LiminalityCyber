package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist_items ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<WatchlistItemEntity>>

    @Query("SELECT * FROM watchlist_items WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<WatchlistItemEntity?>

    @Query("SELECT * FROM watchlist_items ORDER BY addedAt DESC")
    suspend fun getAllOnce(): List<WatchlistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WatchlistItemEntity)

    @Query("UPDATE watchlist_items SET userNote = :note WHERE id = :id")
    suspend fun updateNote(id: String, note: String)

    @Query("DELETE FROM watchlist_items WHERE id = :id")
    suspend fun deleteById(id: String)
}
