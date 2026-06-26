package com.example.sdaworshiptracker.ui.worship

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.WorshipService
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomTextField
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddEditWorshipViewModel(
    private val repository: DataRepository,
    private val serviceId: Int?
) : ViewModel() {
    var sermonTitle by mutableStateOf("")
    var speaker by mutableStateOf("")
    var dateTimestamp by mutableStateOf(System.currentTimeMillis())
    var scripturePassage by mutableStateOf("")
    var sermonNotes by mutableStateOf("")
    var specialMusic by mutableStateOf("")
    var hymnsCsv by mutableStateOf("")

    var isEditMode by mutableStateOf(false)
    var isLoaded by mutableStateOf(false)

    init {
        if (serviceId != null && serviceId != -1) {
            isEditMode = true
            viewModelScope.launch {
                repository.getWorshipServiceById(serviceId).firstOrNull()?.let { service ->
                    sermonTitle = service.sermonTitle
                    speaker = service.speaker
                    dateTimestamp = service.date
                    scripturePassage = service.scripturePassage
                    sermonNotes = service.sermonNotes
                    specialMusic = service.specialMusic
                    hymnsCsv = service.hymns
                }
                isLoaded = true
            }
        } else {
            isLoaded = true
        }
    }

    fun saveWorshipService(onComplete: () -> Unit) {
        viewModelScope.launch {
            val service = WorshipService(
                id = serviceId ?: 0,
                date = dateTimestamp,
                sermonTitle = sermonTitle.trim().ifEmpty { "Sabbath Service" },
                speaker = speaker.trim().ifEmpty { "Guest Speaker" },
                scripturePassage = scripturePassage.trim().ifEmpty { "Scripture Reading" },
                sermonNotes = sermonNotes.trim(),
                specialMusic = specialMusic.trim(),
                hymns = hymnsCsv.replace(" ", "") // clean whitespaces
            )
            if (isEditMode) {
                repository.updateWorshipService(service)
            } else {
                repository.insertWorshipService(service)
            }
            onComplete()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWorshipScreen(
    serviceId: Int?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val formViewModel: AddEditWorshipViewModel = viewModel(
        key = "add_edit_worship_$serviceId",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddEditWorshipViewModel(app.repository, serviceId) as T
            }
        }
    )

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (formViewModel.isEditMode) "Edit Service" else "Plan Worship", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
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
            val dateStr = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(formViewModel.dateTimestamp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CustomTextField(
                    value = formViewModel.sermonTitle,
                    onValueChange = { formViewModel.sermonTitle = it },
                    label = "Sermon Title",
                    placeholder = "e.g., The Blessed Hope"
                )

                CustomTextField(
                    value = formViewModel.speaker,
                    onValueChange = { formViewModel.speaker = it },
                    label = "Speaker / Pastor",
                    placeholder = "e.g., Pastor Ted Wilson"
                )

                // Date Picker trigger
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Date of Service",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Select Date", tint = SdaNavy)
                    }
                }

                CustomTextField(
                    value = formViewModel.scripturePassage,
                    onValueChange = { formViewModel.scripturePassage = it },
                    label = "Scripture Passage",
                    placeholder = "e.g., Revelation 14:6-12"
                )

                CustomTextField(
                    value = formViewModel.specialMusic,
                    onValueChange = { formViewModel.specialMusic = it },
                    label = "Special Music",
                    placeholder = "e.g., Trio by the Andrews Family"
                )

                CustomTextField(
                    value = formViewModel.hymnsCsv,
                    onValueChange = { formViewModel.hymnsCsv = it },
                    label = "Hymn Numbers (comma separated)",
                    placeholder = "e.g., 1, 100, 330"
                )

                CustomTextField(
                    value = formViewModel.sermonNotes,
                    onValueChange = { formViewModel.sermonNotes = it },
                    label = "Sermon Notes / Outline",
                    placeholder = "Enter key outline points here...",
                    singleLine = false,
                    minLines = 6
                )

                Button(
                    onClick = {
                        formViewModel.saveWorshipService {
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SdaNavy)
                ) {
                    Text("Save Service Plan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Material 3 Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = formViewModel.dateTimestamp
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            formViewModel.dateTimestamp = it
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = SdaNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
