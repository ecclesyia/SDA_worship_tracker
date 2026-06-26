package com.example.sdaworshiptracker

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.sdaworshiptracker.ui.main.MainScreen
import com.example.sdaworshiptracker.ui.worship.WorshipDetailScreen
import com.example.sdaworshiptracker.ui.worship.AddEditWorshipScreen
import com.example.sdaworshiptracker.ui.book.BookDetailScreen
import com.example.sdaworshiptracker.ui.book.AddEditBookScreen
import com.example.sdaworshiptracker.ui.hymnal.HymnLyricsScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(
              onItemClick = { navKey -> backStack.add(navKey) },
              modifier = Modifier.safeDrawingPadding()
          )
        }
        entry<WorshipDetail> { key ->
          WorshipDetailScreen(
              serviceId = key.id,
              onBack = { backStack.removeLastOrNull() },
              onEditClick = { id -> backStack.add(AddWorship(id)) },
              onNavigate = { navKey -> backStack.add(navKey) }
          )
        }
        entry<AddWorship> { key ->
          AddEditWorshipScreen(
              serviceId = key.id,
              onBack = { backStack.removeLastOrNull() }
          )
        }
        entry<BookDetail> { key ->
          BookDetailScreen(
              bookId = key.id,
              onBack = { backStack.removeLastOrNull() },
              onEditClick = { id -> backStack.add(AddBook(id)) }
          )
        }
        entry<AddBook> { key ->
          AddEditBookScreen(
              bookId = key.id,
              onBack = { backStack.removeLastOrNull() }
          )
        }
        entry<HymnLyrics> { key ->
          HymnLyricsScreen(
              hymnId = key.id,
              onBack = { backStack.removeLastOrNull() }
          )
        }
      },
  )
}
