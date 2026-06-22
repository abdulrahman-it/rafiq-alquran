package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuranDataStore
import com.example.data.Surah
import com.example.ui.QuranViewModel
import com.example.ui.QuranReadingState
import com.example.ui.theme.QuranAccent
import com.example.ui.theme.QuranDarkBackground
import com.example.ui.theme.QuranPrimary
import com.example.ui.theme.QuranSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranListScreen(
    viewModel: QuranViewModel,
    onNavigateToRead: (Int) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            QuranDataStore.SURAH_LIST
        } else {
            QuranDataStore.SURAH_LIST.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.id.toString() == searchQuery
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "القرآن الكريم",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = QuranPrimary
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            // Download states
            val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
            val downloadStatusString by viewModel.downloadStatusString.collectAsStateWithLifecycle()
            val downloadedSurahCount by viewModel.downloadedSurahCount.collectAsStateWithLifecycle(0)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("بحث عن سورة...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = QuranPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "مسح التصفية"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = QuranPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                    )
                )

                // Pre-caching offline downloadable banner card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = QuranPrimary.copy(alpha = 0.06f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        QuranPrimary.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "تحميل المصحف كاملًا لخارج الاتصال",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = "$downloadedSurahCount / 114 سورة محملة",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuranSecondary
                            )
                        }

                        if (downloadProgress != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = downloadStatusString,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            LinearProgressIndicator(
                                progress = { downloadProgress ?: 0f },
                                modifier = Modifier.fillMaxWidth(),
                                color = QuranPrimary,
                                trackColor = QuranPrimary.copy(alpha = 0.15f)
                            )
                        } else {
                            if (downloadedSurahCount < 114) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.downloadAllSurahs() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QuranPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "ابدأ تحميل المصحف الآن (مجاناً)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = QuranPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "المصحف محمل بالكامل ومتاح للقراءة في أي وقت دون اتصال بالإنترنت.",
                                        fontSize = 11.sp,
                                        color = QuranPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (filteredSurahs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = QuranAccent
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "لم يتم العثور على نتائج مطابقة",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredSurahs, key = { it.id }) { surah ->
                            SurahCardItem(surah = surah, onClick = { onNavigateToRead(surah.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SurahCardItem(surah: Surah, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Verse Number Shield Circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(QuranPrimary.copy(alpha = 0.1f))
                    .border(2.dp, QuranPrimary.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.id.toString(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuranPrimary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "سورة ${surah.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = surah.type,
                        fontSize = 12.sp,
                        color = QuranSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "${surah.versesCount} آية",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReadingScreen(
    surahId: Int,
    viewModel: QuranViewModel,
    onBack: () -> Unit
) {
    val surah = remember(surahId) {
        QuranDataStore.SURAH_LIST.find { it.id == surahId } ?: QuranDataStore.SURAH_LIST[0]
    }

    LaunchedEffect(surahId) {
        viewModel.loadSurahVerses(surah.id, surah.versesCount)
    }

    // Settings
    val systemFontSize by viewModel.readingFontSizeStateFlow.collectAsStateWithLifecycle(24f)
    var fontSize by remember { mutableStateOf(systemFontSize) }
    val isNightModeOverridden by viewModel.nightModeEnabledStateFlow.collectAsStateWithLifecycle(null)
    val darkTheme = isNightModeOverridden ?: androidx.compose.foundation.isSystemInDarkTheme()

    // Create a local color theme specifically for full screen reading
    val readingBackground = if (darkTheme) QuranDarkBackground else Color(0xFFFDFBF7) // Warm paper color
    val readingText = if (darkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) {
                darkColorScheme(background = readingBackground, surface = if (darkTheme) QuranDarkBackground else Color.White)
            } else {
                lightColorScheme(background = readingBackground, surface = Color.White)
            }
        ) {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "سورة ${surah.name}",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            // Dark mode override
                            IconButton(onClick = { viewModel.toggleNightMode(!darkTheme) }) {
                                Icon(
                                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "الوضع الليلي والنهاري",
                                    tint = Color.White
                                )
                            }
                            // Bookmark button
                            IconButton(
                                onClick = {
                                    viewModel.saveBookmark(surah.id, surah.name)
                                    // Toast or indication
                                    android.widget.Toast.makeText(
                                        context,
                                        "تم حفظ السورة كعلامة وقراءة حالية",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkBorder,
                                    contentDescription = "حفظ موضع القراءة",
                                    tint = QuranAccent
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = QuranPrimary
                        )
                    )
                },
                bottomBar = {
                    // Font Sizing control Panel
                    Surface(
                        tonalElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "حجم خط القراءة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Decrease size
                                Button(
                                    onClick = {
                                        if (fontSize > 16f) {
                                            fontSize -= 2f
                                            viewModel.updateFontSize(fontSize)
                                        }
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QuranPrimary.copy(alpha = 0.1f),
                                        contentColor = QuranPrimary
                                    )
                                ) {
                                    Text("أ-", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                Text(
                                    text = fontSize.toInt().toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(30.dp),
                                    textAlign = TextAlign.Center
                                )

                                // Increase size
                                Button(
                                    onClick = {
                                        if (fontSize < 42f) {
                                            fontSize += 2f
                                            viewModel.updateFontSize(fontSize)
                                        }
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QuranPrimary.copy(alpha = 0.1f),
                                        contentColor = QuranPrimary
                                    )
                                ) {
                                    Text("أ+", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                },
                containerColor = readingBackground
            ) { innerPadding ->
                val readingState by viewModel.readingState.collectAsStateWithLifecycle()

                when (val state = readingState) {
                    is QuranReadingState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(color = QuranPrimary)
                                Text(
                                    text = "جاري تحميل آيات سورة ${surah.name} الكريمة...",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = readingText,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "إن قراءته وتدبره تجلب البركة والهدى والسكينة لقلبك.",
                                    fontSize = 12.sp,
                                    color = readingText.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    is QuranReadingState.Success -> {
                        val verses = state.verses
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentPadding = PaddingValues(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                    // Ornate and elegant Surah Description Board
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (darkTheme) Color(0xFF1E293B) else Color(0xFFFFFDF9)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                QuranAccent.copy(alpha = 0.4f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "سُورَةُ ${surah.name}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuranPrimary,
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontFamily.Serif
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = surah.type,
                                        fontSize = 13.sp,
                                        color = QuranSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "•",
                                        fontSize = 14.sp,
                                        color = QuranAccent
                                    )
                                    Text(
                                        text = "${surah.versesCount} آية",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Header bismillah (except surah At-Tawbah 9)
                    if (surahId != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
                                fontSize = (fontSize + 6).sp,
                                color = QuranAccent,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }

                    // Seamless rich flow of Quran Verses wrapping automatically
                    item {
                        val annotatedString = buildAnnotatedString {
                            verses.forEachIndexed { index, verseText ->
                                val cleanedVerse = verseText.trim()
                                append(cleanedVerse)
                                append(" ")
                                
                                // Ornate verse number in beautiful gold style
                                withStyle(
                                    style = SpanStyle(
                                        color = QuranAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (fontSize * 0.9).sp,
                                        fontFamily = FontFamily.Serif
                                    )
                                ) {
                                    append("﴿")
                                    append(convertToArabicDigits(index + 1))
                                    append("﴾")
                                }
                                append("  ") // spaces between consecutive verses
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (darkTheme) Color(0xFF1E293B) else Color(0xFFFFFDF9)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.5.dp,
                                color = QuranAccent.copy(alpha = 0.35f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 20.dp)
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = annotatedString,
                                        fontSize = fontSize.sp,
                                        color = readingText,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Justify,
                                        lineHeight = (fontSize * 1.95).sp, // Generous line spacing for clear diacritics
                                        fontFamily = FontFamily.Serif,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Beautiful checkout / bookmark placement tip
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = QuranPrimary.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "صدق الله العظيم",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuranPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "لقد أكملت قراءة سورة ${surah.name}. يمكنك استعمال زر النجمة لحفظ آخر موضع قراءة.",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "يرجى الانتظار لحين جلب البيانات الموثوقة...",
                                color = readingText
                            )
                        }
                    }
                }
            }
        }
    }
}

// Convert integers to eastern-arabic numeral digits representing authentic mushaf typography
private fun convertToArabicDigits(number: Int): String {
    val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    val numStr = number.toString()
    val builder = StringBuilder()
    for (c in numStr) {
        if (c.isDigit()) {
            builder.append(arabicChars[c - '0'])
        } else {
            builder.append(c)
        }
    }
    return builder.toString()
}
