package dev.briefly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.*
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.*
import androidx.paging.compose.*
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
@OptIn(ExperimentalPagingApi::class)
class Reader @Inject constructor(repo: Repository, private val state: SavedStateHandle) : ViewModel() {
    val dao = repo.dao
    val selection = state.getStateFlow("story", 0L)
    val savedOnly = state.getStateFlow("library", false)
    private val config = PagingConfig(SIZE, initialLoadSize = SIZE * 3, enablePlaceholders = false, prefetchDistance = 2)
    val news = Pager(config, remoteMediator = Feed(repo)) { dao.feed() }.flow.cachedIn(viewModelScope)
    val saved = Pager(config) { dao.library() }.flow.cachedIn(viewModelScope)

    fun open(id: Long) { state["story"] = id }
    fun filter(saved: Boolean) { state["library"] = saved }
    fun bookmark(id: Long, add: Boolean) {
        viewModelScope.launch { if (add) dao.save(Saved(id)) else dao.remove(id) }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val reader by viewModels<Reader>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFF86DACA))
                else lightColorScheme(primary = Color(0xFF00665C), surface = Color(0xFFFFFBF3))
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding().widthIn(max = 680.dp).padding(horizontal = 20.dp)) {
                        val id by reader.selection.collectAsStateWithLifecycle()
                        val library by reader.savedOnly.collectAsStateWithLifecycle()
                        val news = reader.news.collectAsLazyPagingItems()
                        val saved = reader.saved.collectAsLazyPagingItems()
                        val allPosition = rememberLazyListState()
                        val savedPosition = rememberLazyListState()
                        if (id != 0L) Detail(reader, id)
                        else {
                            Text("Briefly", Modifier.padding(vertical = 12.dp), fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.displaySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FilterChip(!library, { reader.filter(false) }, { Text("Latest") })
                                FilterChip(library, { reader.filter(true) }, { Text("Saved") })
                            }
                            Headlines(if (library) saved else news, library,
                                if (library) savedPosition else allPosition, reader::open)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Headlines(items: LazyPagingItems<Story>, library: Boolean, position: LazyListState, open: (Long) -> Unit) {
    val refresh = items.loadState.refresh
    if (refresh is LoadState.Loading) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (refresh is LoadState.Error) {
        TextButton(onClick = items::retry) { Text("Update unavailable · Retry") }
    } else if (items.itemCount == 0 && refresh is LoadState.NotLoading) {
        Text(if (library) "Save a story while reading to find it here." else "No stories published yet.")
        if (!library) TextButton(onClick = items::refresh) { Text("Refresh") }
    }
    LazyColumn(state = position) {
        items(items.itemCount, key = items.itemKey { it.id }) { index ->
            items[index]?.let { story ->
                Column(Modifier.fillMaxWidth().clickable { open(story.id) }.padding(vertical = 16.dp)) {
                    Heading(story)
                    Text(story.body.substringBefore("\n"), maxLines = 2, style = MaterialTheme.typography.bodyMedium,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                HorizontalDivider()
            }
        }
        if (items.itemCount > 0) item(key = "footer") {
            when (items.loadState.append) {
                is LoadState.Loading -> LinearProgressIndicator()
                is LoadState.Error -> TextButton(onClick = items::retry) { Text("Retry older stories") }
                else -> Unit
            }
        }
    }
}

@Composable
private fun Heading(story: Story) {
    Text(story.section.uppercase(), color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelMedium)
    Text(story.title, Modifier.padding(vertical = 6.dp), fontFamily = FontFamily.Serif,
        style = MaterialTheme.typography.headlineSmall)
}

@Composable
private fun Detail(reader: Reader, id: Long) {
    BackHandler { reader.open(0) }
    val story by remember(id) { reader.dao.article(id) }.collectAsStateWithLifecycle(null)
    val saved by remember(id) { reader.dao.saved(id) }.collectAsStateWithLifecycle(null)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        TextButton({ reader.open(0) }) { Text("Back") }
        saved?.let { active ->
            Button({ reader.bookmark(id, !active) }) { Text(if (active) "Remove" else "Save") }
        }
    }
    story?.let {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 20.dp)) {
            Heading(it)
            Text(it.body, style = MaterialTheme.typography.bodyLarge)
        }
    } ?: LinearProgressIndicator()
}
