package com.example.sdaworshiptracker.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.dashboard.DashboardScreen
import com.example.sdaworshiptracker.ui.worship.WorshipListScreen
import com.example.sdaworshiptracker.ui.book.BookTrackerScreen
import com.example.sdaworshiptracker.ui.hymnal.HymnalScreen

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = SdaNavy
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Event, contentDescription = "Worship Log") },
                    label = { Text("Worship") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Book, contentDescription = "Library") },
                    label = { Text("Library") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.MusicNote, contentDescription = "Hymnal") },
                    label = { Text("Hymns") }
                )
            }
        }
    ) { innerPadding ->
        val subModifier = modifier.padding(innerPadding)
        when (selectedTab) {
            0 -> DashboardScreen(onNavigate = onItemClick, modifier = subModifier)
            1 -> WorshipListScreen(onNavigate = onItemClick, modifier = subModifier)
            2 -> BookTrackerScreen(onNavigate = onItemClick, modifier = subModifier)
            3 -> HymnalScreen(onNavigate = onItemClick, modifier = subModifier)
        }
    }
}
