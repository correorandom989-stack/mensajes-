package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMessageDao {
    @Query("SELECT * FROM saved_messages ORDER BY createdAt DESC")
    fun observeAllMessages(): Flow<List<SavedMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SavedMessageEntity): Long

    @Query("UPDATE saved_messages SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM saved_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM saved_messages WHERE content = :content LIMIT 1")
    suspend fun findByContent(content: String): SavedMessageEntity?
}
