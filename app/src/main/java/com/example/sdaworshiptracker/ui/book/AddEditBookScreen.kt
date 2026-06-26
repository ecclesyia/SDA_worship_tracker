package com.example.sdaworshiptracker.ui.book

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.Book
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomTextField
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class AddEditBookViewModel(
    private val repository: DataRepository,
    private val bookId: Int?
) : ViewModel() {
    var title by mutableStateOf("")
    var author by mutableStateOf("")
    var category by mutableStateOf("Devotional")
    var totalPagesString by mutableStateOf("")

    var isEditMode by mutableStateOf(false)
    var isLoaded by mutableStateOf(false)

    private var existingBook: Book? = null

    init {
        if (bookId != null && bookId != -1) {
            isEditMode = true
            viewModelScope.launch {
                repository.getBookById(bookId).firstOrNull()?.let { book ->
                    existingBook = book
                    title = book.title
                    author = book.author
                    category = book.category
                    totalPagesString = book.totalPages.toString()
                }
                isLoaded = true
            }
        } else {
            isLoaded = true
        }
    }

    fun saveBook(onComplete: () -> Unit) {
        viewModelScope.launch {
            val total = totalPagesString.toIntOrNull() ?: 100
            val book = Book(
                id = bookId ?: 0,
                title = title.trim().ifEmpty { "New Book" },
                author = author.trim().ifEmpty { "Unknown Author" },
                category = category,
                totalPages = total,
                currentPage = existingBook?.currentPage ?: 0,
                status = existingBook?.status ?: "TO_READ",
                notes = existingBook?.notes ?: "",
                rating = existingBook?.rating ?: 0,
                dateStarted = existingBook?.dateStarted,
                dateCompleted = existingBook?.dateCompleted
            )
            if (isEditMode) {
                repository.updateBook(book)
            } else {
                repository.insertBook(book)
            }
            onComplete()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookScreen(
    bookId: Int?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val formViewModel: AddEditBookViewModel = viewModel(
        key = "add_edit_book_$bookId",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddEditBookViewModel(app.repository, bookId) as T
            }
        }
    )

    val categories = listOf("Devotional", "Spirit of Prophecy", "Theology", "Hymnal", "Other")
    var dropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (formViewModel.isEditMode) "Edit Book" else "Add New Book", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (!formViewModel.isLoaded) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CustomTextField(
                    value = formViewModel.title,
                    onValueChange = { formViewModel.title = it },
                    label = "Book Title",
                    placeholder = "e.g., Steps to Christ"
                )

                CustomTextField(
                    value = formViewModel.author,
                    onValueChange = { formViewModel.author = it },
                    label = "Author",
                    placeholder = "e.g., Ellen G. White"
                )

                // Custom Category Dropdown selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formViewModel.category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown",
                                modifier = Modifier.clickable { dropdownExpanded = true }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    formViewModel.category = cat
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                CustomTextField(
                    value = formViewModel.totalPagesString,
                    onValueChange = { formViewModel.totalPagesString = it },
                    label = "Total Pages",
                    placeholder = "e.g., 128",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        formViewModel.saveBook {
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SdaNavy)
                ) {
                    Text("Save Book Details", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
