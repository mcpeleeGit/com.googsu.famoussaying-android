package com.googsu.famoussaying

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.googsu.famoussaying.data.noteKey
import com.googsu.famoussaying.data.shareText
import com.googsu.famoussaying.data.Quote
import com.googsu.famoussaying.ui.AuthorScreen
import com.googsu.famoussaying.ui.QuoteViewModel
import com.googsu.famoussaying.ui.theme.FamousSayingTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private val viewModel: QuoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupSharedPreferences()
        loadFavoriteQuotes()

        setContent {
            FamousSayingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }

    private fun setupSharedPreferences() {
        sharedPreferences = getSharedPreferences("FavoriteQuotes", MODE_PRIVATE)
    }

    private fun loadFavoriteQuotes() {
        val gson = Gson()
        val json = sharedPreferences.getString("favorite_quotes", null)
        if (json != null) {
            val type = object : TypeToken<List<Quote>>() {}.type
            val quotes = gson.fromJson<List<Quote>>(json, type)
            viewModel.setFavoriteQuotes(quotes)
        }
    }

    fun saveFavoriteQuotes(quotes: List<Quote>) {
        val gson = Gson()
        val json = gson.toJson(quotes)
        sharedPreferences.edit().putString("favorite_quotes", json).apply()
    }
}

private fun Quote.displayText(): String = text.orEmpty().ifBlank { "명언이 없습니다." }

private fun Quote.displayAuthor(): String = author.orEmpty().ifBlank { "작자 미상" }

private fun Quote.hasSameContent(other: Quote): Boolean =
    displayText() == other.displayText() && displayAuthor() == other.displayAuthor()

private fun Context.copyQuote(quote: Quote) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("명언", quote.displayText())
    clipboard.setPrimaryClip(clip)
    Toast.makeText(this, "명언이 복사되었습니다", Toast.LENGTH_SHORT).show()
}

private fun Context.shareQuote(quote: Quote, note: String) {
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, quote.shareText(note))
        type = "text/plain"
    }
    startActivity(Intent.createChooser(shareIntent, "명언 공유하기"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: QuoteViewModel) {
    val context = LocalContext.current
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var showAuthorInfo by rememberSaveable { mutableStateOf<String?>(null) }
    
    val currentQuote by viewModel.currentQuote.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val favoriteQuotes by viewModel.favoriteQuotes.collectAsState()
    val notes by viewModel.notes.collectAsState()

    // 즐겨찾기 변경 시 저장
    LaunchedEffect(favoriteQuotes) {
        (context as? MainActivity)?.saveFavoriteQuotes(favoriteQuotes)
    }

    BackHandler(enabled = showAuthorInfo != null || showFavorites) {
        if (showAuthorInfo != null) showAuthorInfo = null else showFavorites = false
    }
    if (showAuthorInfo != null) {
        AuthorScreen(author = showAuthorInfo!!, onNavigateBack = { showAuthorInfo = null })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showFavorites) "즐겨찾기" else "마음에 남는 한 문장",
                    style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                NavigationBarItem(selected = !showFavorites, onClick = { showFavorites = false },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("명언") })
                NavigationBarItem(selected = showFavorites, onClick = { showFavorites = true },
                    icon = { Icon(if (showFavorites) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null) }, label = { Text("즐겨찾기") })
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                showAuthorInfo != null -> {
                    AuthorScreen(
                        author = showAuthorInfo!!,
                        onNavigateBack = { showAuthorInfo = null }
                    )
                }
                showFavorites -> {
                    FavoriteQuotesScreen(
                        favoriteQuotes = favoriteQuotes,
                        notes = notes,
                        onSaveNote = viewModel::saveNote,
                        onRemoveFavorite = { quote ->
                            viewModel.toggleFavorite(quote)
                        },
                        onAuthorClick = { author ->
                            showAuthorInfo = author
                        }
                    )
                }
                else -> {
                    QuoteScreen(
                        currentQuote = currentQuote,
                        isLoading = isLoading,
                        error = error,
                        favoriteQuotes = favoriteQuotes,
                        notes = notes,
                        onSaveNote = viewModel::saveNote,
                        onRefresh = { viewModel.loadRandomQuote() },
                        onToggleFavorite = { quote ->
                            viewModel.toggleFavorite(quote)
                        },
                        onAuthorClick = { author ->
                            showAuthorInfo = author
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuoteScreen(
    currentQuote: Quote?,
    isLoading: Boolean,
    error: String?,
    favoriteQuotes: List<Quote>,
    notes: Map<String, String>,
    onSaveNote: (Quote, String) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (Quote) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text("잠시 멈추고, 한 문장을 만나보세요.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                when {
                    isLoading -> StateMessage("명언을 불러오고 있어요", "잠시만 기다려 주세요.", true)
                    error != null -> StateMessage("명언을 가져오지 못했어요", error)
                    currentQuote != null -> QuoteCard(currentQuote,
                        favoriteQuotes.any { it.hasSameContent(currentQuote) },
                        { onToggleFavorite(currentQuote) }, onAuthorClick,
                        notes[currentQuote.noteKey()].orEmpty(), { onSaveNote(currentQuote, it) })
                    else -> StateMessage("새로운 문장을 만나보세요", "아래 버튼을 눌러 명언을 불러오세요.")
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.background) {
            Button(onClick = onRefresh, enabled = !isLoading,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).heightIn(min = 56.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isLoading) "불러오는 중" else if (error != null) "다시 시도" else "다른 명언 보기")
            }
        }
    }
}

@Composable
private fun StateMessage(title: String, description: String, loading: Boolean = false) {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (loading) CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
        else Icon(Icons.Outlined.FavoriteBorder, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(description, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun QuoteCard(
    quote: Quote,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onAuthorClick: (String) -> Unit,
    note: String,
    onSaveNote: (String) -> Unit
) {
    val context = LocalContext.current
    var editing by rememberSaveable(quote.noteKey()) { mutableStateOf(false) }
    var draft by rememberSaveable(quote.noteKey()) { mutableStateOf("") }
    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("나의 메모") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("메모를 저장하면 명언도 즐겨찾기에 보관됩니다. 공유할 때 저장된 메모가 함께 포함됩니다.",
                        style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(value = draft, onValueChange = { draft = it },
                        label = { Text("이 문장에 대한 생각") }, minLines = 3, maxLines = 6,
                        modifier = Modifier.fillMaxWidth())
                    Text("메모를 비우고 저장하면 삭제됩니다.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { onSaveNote(draft); editing = false }) { Text("저장") } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("취소") } }
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("“", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            Text(quote.displayText(), style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth().clickable(onClickLabel = "명언 복사") { context.copyQuote(quote) })
            Surface(onClick = { onAuthorClick(quote.displayAuthor()) }, color = MaterialTheme.colorScheme.surface) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(quote.displayAuthor(), style = MaterialTheme.typography.titleMedium)
                        Text("작가 알아보기", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                }
            }
            if (note.isNotBlank()) {
                Surface(color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("나의 메모", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(note, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            TextButton(onClick = { draft = note; editing = true }) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (note.isBlank()) "메모 남기기" else "메모 수정")
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { context.copyQuote(quote) }) { Text("복사") }
                Row {
                    IconButton(onClick = { context.shareQuote(quote, note) }) {
                        Icon(Icons.Default.Share, contentDescription = if (note.isBlank()) "명언 공유" else "메모와 함께 명언 공유")
                    }
                    IconToggleButton(checked = isFavorite, onCheckedChange = { onToggleFavorite() }) {
                        Icon(if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "즐겨찾기에서 제거" else "즐겨찾기에 추가",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteQuotesScreen(
    favoriteQuotes: List<Quote>,
    notes: Map<String, String>,
    onSaveNote: (Quote, String) -> Unit,
    onRemoveFavorite: (Quote) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Text("다시 읽고 싶은 문장들", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("저장한 명언 ${favoriteQuotes.size}개", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (favoriteQuotes.isEmpty()) {
            item { StateMessage("아직 저장한 명언이 없어요", "마음에 드는 문장의 하트를 눌러 보관하세요.") }
        }
        items(favoriteQuotes) { quote ->
            QuoteCard(quote, true, { onRemoveFavorite(quote) }, onAuthorClick,
                notes[quote.noteKey()].orEmpty(), { onSaveNote(quote, it) })
        }
    }
}
