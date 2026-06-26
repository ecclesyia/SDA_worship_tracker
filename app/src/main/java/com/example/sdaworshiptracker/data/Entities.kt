package com.example.sdaworshiptracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "worship_services")
@Serializable
data class WorshipService(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long, // timestamp
    val sermonTitle: String,
    val speaker: String,
    val scripturePassage: String,
    val sermonNotes: String,
    val specialMusic: String = "",
    val hymns: String = "" // Comma-separated list of hymn IDs (e.g. "1,100")
)

@Entity(tableName = "books")
@Serializable
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val category: String, // e.g., "Devotional", "Spirit of Prophecy", "Theology", "Hymnal", "Other"
    val totalPages: Int,
    val currentPage: Int,
    val status: String, // "TO_READ", "READING", "COMPLETED"
    val notes: String = "",
    val rating: Int = 0,
    val dateStarted: Long? = null,
    val dateCompleted: Long? = null
)

@Entity(tableName = "quotes")
@Serializable
data class Quote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: Int,
    val bookTitle: String,
    val quoteText: String,
    val pageNumber: Int,
    val dateAdded: Long
)

@Entity(tableName = "hymns")
@Serializable
data class Hymn(
    @PrimaryKey val id: Int, // Hymn number
    val title: String,
    val lyrics: String,
    val category: String,
    val isFavorite: Boolean = false
)
