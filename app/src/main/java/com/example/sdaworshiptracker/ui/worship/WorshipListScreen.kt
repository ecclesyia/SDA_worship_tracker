package com.example.sdaworshiptracker.ui.worship

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.AddWorship
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.WorshipDetail
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.WorshipService
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomTextField
import com.example.sdaworshiptracker.ui.components.PremiumGradientCard
import com.example.sdaworshiptracker.ui.components.SpiritualHeader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.*

class WorshipListViewModel(private val repository: DataRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery

    val uiState = combine(
        repository.worshipServices,
        _searchQuery
    ) { services, query ->
        val filtered = if (query.isEmpty()) {
            services
        } else {
            services.filter {
                it.sermonTitle.contains(query, ignoreCase = true) ||
                it.speaker.contains(query, ignoreCase = true) ||
                it.scripturePassage.contains(query, ignoreCase = true)
            }
        }
        WorshipListUiState(services = filtered)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}

data class WorshipListUiState(
    val services: List<WorshipService> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipListScreen(
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val listViewModel: WorshipListViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorshipListViewModel(app.repository) as T
            }
        }
    )

    val state by listViewModel.uiState.collectAsStateWithLifecycle(initialValue = WorshipListUiState())
    val searchQuery by listViewModel.searchQuery.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(AddWorship()) },
                containerColor = SdaGold,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Service")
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
                title = "Worship Log",
                subtitle = "Track sermons, scripture, & service plans"
            )

            // Search bar
            CustomTextField(
                value = searchQuery,
                onValueChange = { listViewModel.onSearchQueryChanged(it) },
                label = "Search sermons, speakers, or scripture...",
                modifier = Modifier.fillMaxWidth()
            )

            if (state.services.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isEmpty()) "No services tracked yet. Tap + to add one." else "No services match your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.services) { service ->
                        WorshipServiceItem(
                            service = service,
                            onClick = { onNavigate(WorshipDetail(service.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorshipServiceItem(
    service: WorshipService,
    onClick: () -> Unit
) {
    val dateStr = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault()).format(Date(service.date))
    
    PremiumGradientCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = SdaGold)
                )
            }
            Text(
                text = service.sermonTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Speaker: ${service.speaker}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = service.scripturePassage,
                    style = MaterialTheme.typography.bodyMedium.copy(color = SdaNavy, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
