package dev.briefly

import android.os.Bundle
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val ink = Color(0xFF073C32)
private val sun = Color(0xFFFFE477)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val reader by viewModels<Reader>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val id by reader.selection.collectAsStateWithLifecycle()
            val library by reader.savedOnly.collectAsStateWithLifecycle()
            val news = reader.news.collectAsLazyPagingItems()
            val saved = reader.saved.collectAsLazyPagingItems()
            val allPosition = rememberLazyListState()
            val savedPosition = rememberLazyListState()
            val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFFFFA580))
            else lightColorScheme(primary = Color(0xFFB33713), surface = Color(0xFFFFF8E8),
                onSurface = ink, surfaceVariant = Color(0xFFE1F2CA))
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = if (library && id == 0L) colors.surfaceVariant else colors.surface,
                    contentColor = colors.onSurface) {
                    Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                        Column(Modifier.widthIn(max = 680.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                            if (id != 0L) Detail(reader, id)
                            else {
                                Box(Modifier.weight(1f)) {
                                    Headlines(if (library) saved else news, library,
                                        if (library) savedPosition else allPosition, reader::open)
                                }
                                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                    .background(ink, RoundedCornerShape(32.dp)).padding(5.dp)) {
                                    listOf("Latest", "Saved").forEachIndexed { index, label ->
                                        val active = library == (index == 1)
                                        Button({ reader.filter(index == 1) }, Modifier.weight(1f).heightIn(min = 48.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (active) sun else ink,
                                                contentColor = if (active) ink else Color.White)) {
                                            Text(label, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrintTitle(title: String, size: Int) {
    Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black,
        fontSize = size.sp, lineHeight = (size + 2).sp, letterSpacing = (-0.6).sp)
}

@Composable
private fun Art(story: Story, modifier: Modifier) {
    Image(painterResource(artwork(story)), null, modifier, contentScale = ContentScale.Crop)
}

@Composable
private fun Heading(story: Story, size: Int) {
    Text(story.section.uppercase(), color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 12.sp)
    PrintTitle(story.title, size)
}

@Composable
private fun Headlines(items: LazyPagingItems<Story>, library: Boolean, position: LazyListState, open: (Long) -> Unit) {
    val refresh = items.loadState.refresh
    LazyColumn(state = position) {
        item(key = "masthead") {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { PrintTitle(if (library) "Saved" else "Briefly", 48) }
                Image(painterResource(R.drawable.press31), null, Modifier.size(78.dp))
            }
            HorizontalDivider(color = LocalContentColor.current)
            if (items.itemCount > 0) {
                Text(if (library) "Your bookmarks · Available offline" else "✓  Stories shown here are ready offline",
                    Modifier.padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
            if (refresh is LoadState.Loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (refresh is LoadState.Error) {
                TextButton(onClick = items::retry) { Text("Update unavailable · Retry") }
            } else if (items.itemCount == 0 && refresh is LoadState.NotLoading) {
                Text(if (library) "Save a story while reading to find it here." else "No stories published yet.",
                    Modifier.padding(vertical = 24.dp))
                if (!library) TextButton(onClick = items::refresh) { Text("Refresh") }
            }
        }
        items(items.itemCount, key = items.itemKey { it.id }) { index ->
            items[index]?.let { story ->
                val paper = if (library) Modifier.padding(vertical = 8.dp)
                    .background(MaterialTheme.colorScheme.surface).border(1.dp, LocalContentColor.current)
                else Modifier
                Box(paper.fillMaxWidth().clickable { open(story.id) }) {
                    Column(Modifier.padding(horizontal = if (library) 14.dp else 0.dp, vertical = 14.dp)) {
                        if (index == 0) {
                            Art(story, Modifier.fillMaxWidth().aspectRatio(2.15f))
                            Spacer(Modifier.height(10.dp))
                            Heading(story, 30)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).padding(end = 10.dp)) { Heading(story, 21) }
                                Art(story, Modifier.size(88.dp))
                            }
                        }
                    }
                    if (library) Canvas(Modifier.size(24.dp).align(Alignment.TopEnd)) {
                        drawPath(androidx.compose.ui.graphics.Path().apply {
                            lineTo(size.width, 0f)
                            lineTo(size.width, size.height)
                            close()
                        }, Color(0xFFFF642A))
                    }
                }
                if (!library) HorizontalDivider()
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
private fun Detail(reader: Reader, id: Long) {
    BackHandler { reader.open(0) }
    val story by remember(id) { reader.dao.article(id) }.collectAsStateWithLifecycle(null)
    val saved by remember(id) { reader.dao.saved(id) }.collectAsStateWithLifecycle(null)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        TextButton({ reader.open(0) }) { Text("Back") }
        PrintTitle("Briefly", 22)
        saved?.let { active ->
            Button({ reader.bookmark(id, !active) }, colors = ButtonDefaults.buttonColors(
                containerColor = if (active) sun else ink, contentColor = if (active) ink else Color.White)) {
                Text(if (active) "Remove" else "Save")
            }
        }
    }
    HorizontalDivider(color = LocalContentColor.current)
    story?.let {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 18.dp)) {
            Heading(it, 32)
            Art(it, Modifier.fillMaxWidth().padding(vertical = 16.dp).aspectRatio(2.25f))
            Text(it.body, fontFamily = FontFamily.Serif, fontSize = 19.sp, lineHeight = 28.sp)
            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Text("✓  Available offline on this device", Modifier.padding(vertical = 14.dp),
                style = MaterialTheme.typography.bodyMedium)
        }
    } ?: LinearProgressIndicator()
}
