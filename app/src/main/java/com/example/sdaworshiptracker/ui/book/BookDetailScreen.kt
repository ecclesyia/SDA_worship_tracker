package com.example.sdaworshiptracker.ui.book

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.Book
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.Quote
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomProgressBar
import com.example.sdaworshiptracker.ui.components.CustomTextField
import com.example.sdaworshiptracker.ui.components.PremiumGradientCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val repository: DataRepository,
    private val bookId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookDetailUiState())
    val uiState = _uiState

    init {
        loadBookData()
    }

    private fun loadBookData() {
        viewModelScope.launch {
            repository.getBookById(bookId).collect { book ->
                if (book != null) {
                    repository.getQuotesForBook(bookId).collect { quotes ->
                        _uiState.value = BookDetailUiState(
                            isLoading = false,
                            book = book,
                            quotes = quotes
                        )
                    }
                } else {
                    _uiState.value = BookDetailUiState(isLoading = false, book = null)
                }
            }
        }
    }

    fun updateReadingProgress(currentPage: Int) {
        viewModelScope.launch {
            _uiState.value.book?.let { book ->
                val validatedPage = currentPage.coerceIn(0, book.totalPages)
                val newStatus = when {
                    validatedPage >= book.totalPages -> "COMPLETED"
                    validatedPage > 0 -> "READING"
                    else -> "TO_READ"
                }
                repository.updateBook(
                    book.copy(
                        currentPage = validatedPage,
                        status = newStatus,
                        dateStarted = if (book.dateStarted == null && validatedPage > 0) System.currentTimeMillis() else book.dateStarted,
                        dateCompleted = if (newStatus == "COMPLETED") System.currentTimeMillis() else book.dateCompleted
                    )
                )
            }
        }
    }

    fun updateBookNotes(notes: String) {
        viewModelScope.launch {
            _uiState.value.book?.let { book ->
                repository.updateBook(book.copy(notes = notes))
            }
        }
    }

    fun addQuote(quoteText: String, pageNumber: Int) {
        viewModelScope.launch {
            _uiState.value.book?.let { book ->
                val quote = Quote(
                    bookId = book.id,
                    bookTitle = book.title,
                    quoteText = quoteText,
                    pageNumber = pageNumber,
                    dateAdded = System.currentTimeMillis()
                )
                repository.insertQuote(quote)
            }
        }
    }

    fun deleteBook(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value.book?.let {
                repository.deleteBook(it)
                onSuccess()
            }
        }
    }
}

data class BookDetailUiState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val quotes: List<Quote> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val detailViewModel: BookDetailViewModel = viewModel(
        key = "book_detail_$bookId",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookDetailViewModel(app.repository, bookId) as T
            }
        }
    )

    val state by detailViewModel.uiState.collectAsStateWithLifecycle()

    var showProgressDialog by remember { mutableStateOf(false) }
    var showQuoteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Details", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onEditClick(bookId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Book")
                    }
                    IconButton(onClick = {
                        detailViewModel.deleteBook {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Book", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.book == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Book not found.")
            }
        } else {
            val book = state.book!!
            val progress = book.currentPage.toFloat() / book.totalPages.toFloat()
            val progressPercent = (progress * 100).toInt()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Book Title Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(85.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SdaNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = book.title.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(color = SdaGold, fontWeight = FontWeight.Bold)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "by ${book.author}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Category: ${book.category}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = SdaGold)
                        )
                    }
                }

                // Progress Tracker Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reading Progress",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { showProgressDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SdaNavy),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Log Pages", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        CustomProgressBar(progress = progress)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Page ${book.currentPage} of ${book.totalPages}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "$progressPercent% Completed",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = SdaGold)
                            )
                        }
                    }
                }

                // Study / Reading Notes Section
                Text(
                    text = "Study Notes & Reflections",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                    color = MaterialTheme.colorScheme.primary
                )
                
                var notesText by remember { mutableStateOf(book.notes) }
                CustomTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        detailViewModel.updateBookNotes(it)
                    },
                    label = "Log your reflections & study notes...",
                    singleLine = false,
                    minLines = 4
                )

                // Quotes Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved Quotes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { showQuoteDialog = true }) {
                        Icon(Icons.Default.FormatQuote, contentDescription = "Add Quote", tint = SdaGold)
                    }
                }

                if (state.quotes.isEmpty()) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No quotes saved from this book yet.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.quotes.forEach { quote ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "\"${quote.quoteText}\"",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                            lineHeight = 20.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "— Page ${quote.pageNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = SdaGold),
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Progress Dialog
    if (showProgressDialog && state.book != null) {
        var pageInput by remember { mutableStateOf(state.book!!.currentPage.toString()) }
        AlertDialog(
            onDismissRequest = { showProgressDialog = false },
            title = { Text("Update Page Progress", fontFamily = FontFamily.Serif) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter current page number (Max: ${state.book!!.totalPages}):")
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { pageInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pageInput.toIntOrNull()?.let {
                            detailViewModel.updateReadingProgress(it)
                        }
                        showProgressDialog = false
                    }
                ) {
                    Text("Update", color = SdaNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProgressDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Quote Dialog
    if (showQuoteDialog && state.book != null) {
        var quoteInput by remember { mutableStateOf("") }
        var pageNumInput by remember { mutableStateOf(state.book!!.currentPage.toString()) }
        AlertDialog(
            onDismissRequest = { showQuoteDialog = false },
            title = { Text("Log Inspiring Quote", fontFamily = FontFamily.Serif) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = quoteInput,
                        onValueChange = { quoteInput = it },
                        label = { Text("Quote Text") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pageNumInput,
                        onValueChange = { pageNumInput = it },
                        label = { Text("Page Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (quoteInput.isNotEmpty()) {
                            detailViewModel.addQuote(
                                quoteText = quoteInput,
                                pageNumber = pageNumInput.toIntOrNull() ?: state.book!!.currentPage
                            )
                        }
                        showQuoteDialog = false
                    }
                ) {
                    Text("Save Quote", color = SdaNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
