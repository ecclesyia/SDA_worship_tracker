package com.example.sdaworshiptracker.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.BookDetail
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.WorshipDetail
import com.example.sdaworshiptracker.data.Book
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.WorshipService
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomProgressBar
import com.example.sdaworshiptracker.ui.components.PremiumGradientCard
import com.example.sdaworshiptracker.ui.components.SpiritualHeader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DashboardViewModel(private val repository: DataRepository) : ViewModel() {
    val uiState = combine(
        repository.worshipServices,
        repository.books
    ) { services, books ->
        val nextService = services.firstOrNull { it.date >= System.currentTimeMillis() - 1000 * 60 * 60 * 4 } // up to 4 hours in the past
            ?: services.firstOrNull() // fallback
            
        val activeBook = books.firstOrNull { it.status == "READING" }
            ?: books.firstOrNull { it.status == "TO_READ" }
            
        DashboardUiState(
            nextService = nextService,
            activeBook = activeBook,
            completedBooksCount = books.count { it.status == "COMPLETED" },
            worshipCount = services.size
        )
    }

    suspend fun incrementBookPage(book: Book) {
        if (book.currentPage < book.totalPages) {
            val nextPage = book.currentPage + 1
            val nextStatus = if (nextPage >= book.totalPages) "COMPLETED" else "READING"
            val updated = book.copy(
                currentPage = nextPage,
                status = nextStatus,
                dateCompleted = if (nextStatus == "COMPLETED") System.currentTimeMillis() else book.dateCompleted
            )
            repository.updateBook(updated)
        }
    }
}

data class DashboardUiState(
    val nextService: WorshipService? = null,
    val activeBook: Book? = null,
    val completedBooksCount: Int = 0,
    val worshipCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    val coroutineScope = rememberCoroutineScope()
    
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(app.repository) as T
            }
        }
    )

    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle(initialValue = DashboardUiState())
    
    // Devotional/Quote of the day
    val quotes = listOf(
        "\"The Lord is in His holy temple; let all the earth keep silence before Him.\" — Habakkuk 2:20",
        "\"Consecrate yourself to God in the morning; make this your very first work.\" — Ellen G. White, Steps to Christ",
        "\"The great controversy is ending. The battle is almost won.\" — Ellen G. White",
        "\"Cast your burden on the Lord, and He shall sustain you.\" — Psalm 55:22",
        "\"We have nothing to fear for the future, except as we shall forget the way the Lord has led us.\" — Ellen G. White"
    )
    val quoteOfTheDay = remember { quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size] }

    // Date formatting
    val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    val formattedDate = sdf.format(Date())
    
    val isSaturday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY
    val greeting = if (isSaturday) "Happy Sabbath!" else "Welcome to Worship"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Spiritual Header
        SpiritualHeader(
            title = greeting,
            subtitle = formattedDate
        )

        // Inspirational quote
        PremiumGradientCard(
            modifier = Modifier.fillMaxWidth(),
            colors = listOf(SdaNavy.copy(alpha = 0.05f), SdaGold.copy(alpha = 0.05f))
        ) {
            Column {
                Text(
                    text = "Daily Inspiration",
                    style = MaterialTheme.typography.labelMedium.copy(color = SdaGold, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = quoteOfTheDay,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        // Worship Card
        Text(
            text = "Next Worship Service",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
            color = MaterialTheme.colorScheme.primary
        )
        
        if (state.nextService != null) {
            val service = state.nextService!!
            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(service.date))
            
            PremiumGradientCard(
                modifier = Modifier.fillMaxWidth(),
                colors = listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.03f), MaterialTheme.colorScheme.surface),
                onClick = { onNavigate(WorshipDetail(service.id)) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(SdaNavy.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Event, contentDescription = "Worship", tint = SdaNavy)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = service.sermonTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Speaker: ${service.speaker}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "$dateStr | ${service.scripturePassage}",
                            style = MaterialTheme.typography.bodySmall.copy(color = SdaGold, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No services planned yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Book Reading Card
        Text(
            text = "Active Reading Progress",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
            color = MaterialTheme.colorScheme.primary
        )

        if (state.activeBook != null) {
            val book = state.activeBook!!
            val progress = book.currentPage.toFloat() / book.totalPages.toFloat()
            val progressPercent = (progress * 100).toInt()

            PremiumGradientCard(
                modifier = Modifier.fillMaxWidth(),
                colors = listOf(SdaGold.copy(alpha = 0.03f), MaterialTheme.colorScheme.surface),
                onClick = { onNavigate(BookDetail(book.id)) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Premium Book Cover Simulator
                        Box(
                            modifier = Modifier
                                .width(50.dp)
                                .height(70.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.verticalGradient(listOf(SdaNavy, SdaNavy.copy(alpha = 0.8f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = book.title.take(1),
                                style = MaterialTheme.typography.titleMedium.copy(color = SdaGold, fontWeight = FontWeight.Bold)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "by ${book.author}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "Page ${book.currentPage} of ${book.totalPages} ($progressPercent%)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = SdaNavy)
                            )
                        }
                        
                        // Increment Page button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SdaGold.copy(alpha = 0.1f))
                                .clickable {
                                    coroutineScope.launch {
                                        dashboardViewModel.incrementBookPage(book)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Next Page",
                                tint = SdaGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    CustomProgressBar(progress = progress)
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active books. Start reading to track progress!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${state.worshipCount}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = SdaNavy)
                    )
                    Text(
                        text = "Worship Services",
                        style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${state.completedBooksCount}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = SdaGold)
                    )
                    Text(
                        text = "Books Finished",
                        style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}
