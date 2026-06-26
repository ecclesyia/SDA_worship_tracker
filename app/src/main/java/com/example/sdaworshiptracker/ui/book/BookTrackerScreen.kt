package com.example.sdaworshiptracker.ui.book

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.AddBook
import com.example.sdaworshiptracker.BookDetail
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.Book
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.theme.*
import com.example.sdaworshiptracker.ui.components.CustomProgressBar
import com.example.sdaworshiptracker.ui.components.PremiumGradientCard
import com.example.sdaworshiptracker.ui.components.SpiritualHeader

class BookTrackerViewModel(private val repository: DataRepository) : ViewModel() {
    val readingBooks = repository.getBooksByStatus("READING")
    val toReadBooks = repository.getBooksByStatus("TO_READ")
    val completedBooks = repository.getBooksByStatus("COMPLETED")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookTrackerScreen(
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val trackerViewModel: BookTrackerViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookTrackerViewModel(app.repository) as T
            }
        }
    )

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Reading", "To Read", "Completed")

    val readingList by trackerViewModel.readingBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    val toReadList by trackerViewModel.toReadBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    val completedList by trackerViewModel.completedBooks.collectAsStateWithLifecycle(initialValue = emptyList())

    val currentList = when (selectedTab) {
        0 -> readingList
        1 -> toReadList
        else -> completedList
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(AddBook()) },
                containerColor = SdaGold,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Book")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SpiritualHeader(
                title = "Library Tracker",
                subtitle = "Read, log, and study spiritual books"
            )

            // Tabs selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = SdaNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = SdaGold
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            if (currentList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val emptyMessage = when (selectedTab) {
                        0 -> "No books currently reading. Start one from 'To Read'!"
                        1 -> "No books on your reading list. Tap + to add."
                        else -> "No completed books yet. Keep reading!"
                    }
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(currentList) { book ->
                        BookItem(
                            book = book,
                            onClick = { onNavigate(BookDetail(book.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookItem(
    book: Book,
    onClick: () -> Unit
) {
    // Select cover brush based on category
    val coverBrush = when (book.category.lowercase()) {
        "devotional" -> Brush.verticalGradient(listOf(SdaTeal, SdaTeal.copy(alpha = 0.8f)))
        "spirit of prophecy" -> Brush.verticalGradient(listOf(SdaNavy, SdaNavy.copy(alpha = 0.8f)))
        "theology" -> Brush.verticalGradient(listOf(SdaGold, SdaGold.copy(alpha = 0.8f)))
        else -> Brush.verticalGradient(listOf(Slate800, Slate800.copy(alpha = 0.8f)))
    }

    PremiumGradientCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Book cover design
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(coverBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = book.title.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (book.category.lowercase() == "theology") SdaNavy else SdaGold,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "by ${book.author}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (book.status == "READING") {
                    val progress = book.currentPage.toFloat() / book.totalPages.toFloat()
                    val progressPercent = (progress * 100).toInt()
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Page ${book.currentPage}/${book.totalPages}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = SdaNavy)
                        )
                    }
                    CustomProgressBar(progress = progress)
                } else if (book.status == "COMPLETED") {
                    Text(
                        text = "Completed | Rating: ${"★".repeat(book.rating)}${"☆".repeat(5 - book.rating)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SdaGold, fontWeight = FontWeight.SemiBold)
                    )
                } else {
                    Text(
                        text = "To Read | ${book.totalPages} pages",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}
