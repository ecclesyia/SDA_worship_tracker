package com.example.sdaworshiptracker

import android.app.Application
import com.example.sdaworshiptracker.data.AppDatabase
import com.example.sdaworshiptracker.data.DefaultDataRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class SdaWorshipTrackerApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy {
        DefaultDataRepository(
            database.worshipDao(),
            database.bookDao(),
            database.quoteDao(),
            database.hymnDao()
        )
    }
}
