package com.example.sdaworshiptracker.ui.hymnal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdaworshiptracker.SdaWorshipTrackerApplication
import com.example.sdaworshiptracker.data.DataRepository
import com.example.sdaworshiptracker.data.Hymn
import com.example.sdaworshiptracker.theme.SdaGold
import com.example.sdaworshiptracker.theme.SdaNavy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class HymnLyricsViewModel(
    private val repository: DataRepository,
    private val hymnId: Int
) : ViewModel() {
    private val _hymn = MutableStateFlow<Hymn?>(null)
    val hymn = _hymn

    init {
        loadHymn()
    }

    private fun loadHymn() {
        viewModelScope.launch {
            _hymn.value = repository.getHymnById(hymnId)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            _hymn.value?.let { h ->
                val updated = h.copy(isFavorite = !h.isFavorite)
                repository.updateHymn(updated)
                _hymn.value = updated
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HymnLyricsScreen(
    hymnId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as SdaWorshipTrackerApplication
    
    val lyricsViewModel: HymnLyricsViewModel = viewModel(
        key = "hymn_lyrics_$hymnId",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HymnLyricsViewModel(app.repository, hymnId) as T
            }
        }
    )

    val hymn by lyricsViewModel.hymn.collectAsState()
    var lyricsTextSize by remember { mutableStateOf(18f) } // default text size in sp

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (hymn != null) "Hymn #${hymn!!.id}" else "Hymn Lyrics", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Zoom out button
                    IconButton(onClick = { if (lyricsTextSize > 12f) lyricsTextSize -= 2f }) {
                        Icon(Icons.Default.TextFormat, contentDescription = "Decrease Font Size", modifier = Modifier.size(16.dp))
                    }
                    // Zoom in button
                    IconButton(onClick = { if (lyricsTextSize < 32f) lyricsTextSize += 2f }) {
                        Icon(Icons.Default.TextFormat, contentDescription = "Increase Font Size", modifier = Modifier.size(24.dp))
                    }
                    // Favorite button
                    IconButton(onClick = { lyricsViewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (hymn?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (hymn?.isFavorite == true) MaterialTheme.colorScheme.error else SdaNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (hymn == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val h = hymn!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = h.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = h.category,
                    style = MaterialTheme.typography.bodyMedium.copy(color = SdaGold, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = h.lyrics,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = lyricsTextSize.sp,
                                lineHeight = (lyricsTextSize * 1.4f).sp,
                                fontFamily = FontFamily.Serif
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
