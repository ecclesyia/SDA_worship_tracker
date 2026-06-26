package com.example.sdaworshiptracker

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data class WorshipDetail(val id: Int) : NavKey
@Serializable data class AddWorship(val id: Int? = null) : NavKey

@Serializable data class BookDetail(val id: Int) : NavKey
@Serializable data class AddBook(val id: Int? = null) : NavKey

@Serializable data class HymnLyrics(val id: Int) : NavKey
