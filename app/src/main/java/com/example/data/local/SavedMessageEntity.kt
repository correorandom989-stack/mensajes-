package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_messages")
data class SavedMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val categoryLabel: String,
    val toneLabel: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
