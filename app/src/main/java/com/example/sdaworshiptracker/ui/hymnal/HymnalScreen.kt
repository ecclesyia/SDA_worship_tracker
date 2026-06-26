package com.example.sdaworshiptracker.ui.hymnal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.sdaworshiptracker.HymnLyrics
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.Hymn
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import com.example.sdaworshiptracker.ui.components.CustomTextField
import com.example.sdaworshiptracker.ui.components.PremiumGradientCard
import com.example.sdaworshiptracker.ui.components.SpiritualHeader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class HymnalViewModel(private val repository: DataRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery

    val favoriteHymns = repository.favoriteHymns

    private val _searchResults = MutableStateFlow<List<Hymn>>(emptyList())
    val searchResults = _searchResults

    init {
        viewModelScope.launch {
            _searchQuery.collect { query ->
                repository.searchHymns(query).collect { results ->
                    _searchResults.value = results
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(hymn: Hymn) {
        viewModelScope.launch {
            repository.updateHymn(hymn.copy(isFavorite = !hymn.isFavorite))
        }
    }
}

@Composable
fun HymnalScreen(
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val hymnalViewModel: HymnalViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HymnalViewModel(app.repository) as T
            }
        }
    )

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All Hymns", "Favorites")

    val searchQuery by hymnalViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by hymnalViewModel.searchResults.collectAsStateWithLifecycle(initialValue = emptyList())
    val favoriteHymns by hymnalViewModel.favoriteHymns.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SpiritualHeader(
            title = "SDA Hymnal",
            subtitle = "Praise the Lord with songs and worship"
        )

        // Tabs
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

        if (selectedTab == 0) {
            // Search Bar
            CustomTextField(
                value = searchQuery,
                onValueChange = { hymnalViewModel.onSearchQueryChanged(it) },
                label = "Search by number, title, or lyric snippet...",
                modifier = Modifier.fillMaxWidth()
            )

            if (searchResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isEmpty()) "Loading Hymns..." else "No hymns found matching your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(searchResults) { hymn ->
                        HymnItem(
                            hymn = hymn,
                            onClick = { onNavigate(HymnLyrics(hymn.id)) },
                            onFavToggle = { hymnalViewModel.toggleFavorite(hymn) }
                        )
                    }
                }
            }
        } else {
            if (favoriteHymns.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No favorite hymns added yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(favoriteHymns) { hymn ->
                        HymnItem(
                            hymn = hymn,
                            onClick = { onNavigate(HymnLyrics(hymn.id)) },
                            onFavToggle = { hymnalViewModel.toggleFavorite(hymn) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HymnItem(
    hymn: Hymn,
    onClick: () -> Unit,
    onFavToggle: () -> Unit
) {
    PremiumGradientCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onFavToggle() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hymn.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (hymn.isFavorite) MaterialTheme.colorScheme.error else SdaGold
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${hymn.id}. ${hymn.title}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hymn.category,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
