package com.example.data.local

import kotlinx.coroutines.flow.Flow

class MessageRepository(private val dao: SavedMessageDao) {
    val allMessages: Flow<List<SavedMessageEntity>> = dao.observeAllMessages()

    suspend fun saveMessage(
        title: String,
        content: String,
        categoryLabel: String,
        toneLabel: String,
        isFavorite: Boolean = true
    ): Long {
        val existing = dao.findByContent(content)
        if (existing != null) {
            dao.updateFavorite(existing.id, isFavorite)
            return existing.id
        }
        return dao.insertMessage(
            SavedMessageEntity(
                title = title,
                content = content,
                categoryLabel = categoryLabel,
                toneLabel = toneLabel,
                isFavorite = isFavorite
            )
        )
    }

    suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteMessage(id: Long) {
        dao.deleteById(id)
    }
}
