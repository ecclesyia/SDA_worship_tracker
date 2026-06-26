package com.example.sdaworshiptracker.ui.worship

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.AddWorship
import com.example.sdaworshiptracker.HymnLyrics
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.Hymn
import com.example.sdaworshiptracker.data.WorshipService
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WorshipDetailViewModel(
    private val repository: DataRepository,
    private val serviceId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(WorshipDetailUiState())
    val uiState = _uiState

    init {
        loadService()
    }

    private fun loadService() {
        viewModelScope.launch {
            repository.getWorshipServiceById(serviceId).collect { service ->
                if (service != null) {
                    val ids = service.hymns.split(",").mapNotNull { it.trim().toIntOrNull() }
                    val hymns = ids.mapNotNull { repository.getHymnById(it) }
                    _uiState.value = WorshipDetailUiState(
                        isLoading = false,
                        service = service,
                        hymns = hymns
                    )
                } else {
                    _uiState.value = WorshipDetailUiState(isLoading = false, service = null)
                }
            }
        }
    }

    fun deleteService(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value.service?.let {
                repository.deleteWorshipService(it)
                onSuccess()
            }
        }
    }
}

data class WorshipDetailUiState(
    val isLoading: Boolean = true,
    val service: WorshipService? = null,
    val hymns: List<Hymn> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipDetailScreen(
    serviceId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val detailViewModel: WorshipDetailViewModel = viewModel(
        key = "worship_detail_$serviceId",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorshipDetailViewModel(app.repository, serviceId) as T
            }
        }
    )

    val state by detailViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Service Details", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onEditClick(serviceId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = {
                        detailViewModel.deleteService {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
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
        } else if (state.service == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Worship service not found.")
            }
        } else {
            val service = state.service!!
            val dateStr = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(Date(service.date))
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Column {
                    Text(
                        text = service.sermonTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.bodyMedium.copy(color = SdaGold, fontWeight = FontWeight.SemiBold)
                    )
                }

                // Info Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoRow(label = "Speaker", value = service.speaker)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        InfoRow(label = "Scripture Passage", value = service.scripturePassage)
                        if (service.specialMusic.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            InfoRow(label = "Special Music", value = service.specialMusic)
                        }
                    }
                }

                // Hymns Section
                if (state.hymns.isNotEmpty()) {
                    Text(
                        text = "Worship Hymns",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.hymns.forEach { hymn ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onNavigate(HymnLyrics(hymn.id)) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SdaGold.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.MusicNote, contentDescription = "Hymn", tint = SdaGold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hymn.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Hymn #${hymn.id} | ${hymn.category}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                            }
                        }
                    }
                }

                // Sermon Notes Section
                Text(
                    text = "Sermon Notes",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                    color = MaterialTheme.colorScheme.primary
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = service.sermonNotes.ifEmpty { "No notes recorded for this sermon." },
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        )
    }
}
