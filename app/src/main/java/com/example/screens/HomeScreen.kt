package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.QuranViewModel
import com.example.ui.theme.QuranAccent
import com.example.ui.theme.QuranPrimary
import com.example.ui.theme.QuranSecondary
import com.example.data.QuranDataStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.Manifest
import android.os.Build
import androidx.compose.animation.AnimatedVisibility

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: QuranViewModel,
    onNavigateToQuran: () -> Unit,
    onNavigateToQuranRead: (Int) -> Unit,
    onNavigateToAzkar: () -> Unit,
    onNavigateToDuas: () -> Unit,
    onNavigateToTasbeeh: () -> Unit
) {
    // Collect reactive states with lifecycle
    val dailySpiritualData = remember { QuranDataStore.getDailySpiritualData() }
    val lastReadId by viewModel.lastReadSurahIdStateFlow.collectAsStateWithLifecycle(1)
    val lastReadName by viewModel.lastReadSurahNameStateFlow.collectAsStateWithLifecycle("الفاتحة")
    val lastReadTime by viewModel.lastReadTimeStateFlow.collectAsStateWithLifecycle("لم يبدأ بعد")
    val tasbeehs by viewModel.tasbeehCounts.collectAsStateWithLifecycle()

    val totalTasbeehToday = tasbeehs.sumOf { it.dailyCount }

    val context = LocalContext.current
    
    val morningEnabled by viewModel.morningNotificationEnabled.collectAsStateWithLifecycle(false)
    val morningTime by viewModel.morningNotificationTime.collectAsStateWithLifecycle("07:00")
    val eveningEnabled by viewModel.eveningNotificationEnabled.collectAsStateWithLifecycle(false)
    val eveningTime by viewModel.eveningNotificationTime.collectAsStateWithLifecycle("17:00")

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            android.widget.Toast.makeText(context, "تم منح الصلاحية! يمكنك الآن تفعيل التنبيهات المباركة.", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            android.widget.Toast.makeText(context, "تم رفض الصلاحية، لا يمكن تفعيل التنبيهات بدونها.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun checkAndToggle(type: String, currentVal: Boolean) {
        if (!currentVal && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        
        if (type == "morning") {
            viewModel.toggleMorningNotification(context, !currentVal)
        } else {
            viewModel.toggleEveningNotification(context, !currentVal)
        }
    }

    // Enforce RTL fully for Arabic app experience
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "رَفِيقُ القُرْآن",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = QuranPrimary
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Premium Welcome Card with Elegant Islamic Geometric Background Brush
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = QuranPrimary)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            QuranPrimary,
                                            Color(0xFF047857), // Mid green emerald
                                            QuranSecondary
                                        )
                                    )
                                )
                                .padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AllInclusive,
                                        contentDescription = null,
                                        tint = QuranAccent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "السلام عليكم ورحمة الله",
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "مرحباً بك مجدداً في واحتك الروحية. نسأل الله أن يتقبل منا ومنك صالح الأعمال ويجعل القرآن ربيع قلوبنا.",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }

                // 2. Large Interactive Navigation Buttons Grid (Quran, Azkar, Duas, Sabhah)
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "الأقسام الرئيسية",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GridItemButton(
                                title = "القرآن الكريم",
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                tintColor = QuranPrimary,
                                onClick = onNavigateToQuran,
                                modifier = Modifier.weight(1f)
                            )
                            GridItemButton(
                                title = "الأذكار اليومية",
                                icon = Icons.Default.NotificationsActive,
                                tintColor = QuranSecondary,
                                onClick = onNavigateToAzkar,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GridItemButton(
                                title = "الأدعية المأثورة",
                                icon = Icons.Default.Favorite,
                                tintColor = QuranAccent,
                                onClick = onNavigateToDuas,
                                modifier = Modifier.weight(1f)
                            )
                            GridItemButton(
                                title = "السبحة الإلكترونية",
                                icon = Icons.Default.Star,
                                tintColor = Color(0xFF8B5CF6), // Purple accent
                                onClick = onNavigateToTasbeeh,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. Last Read / Resume Reading Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(QuranPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = "آخر سورة تمت قراءتها",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "سورة $lastReadName",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "تاريخ القراءة: $lastReadTime",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                            Button(
                                onClick = { onNavigateToQuranRead(lastReadId) },
                                colors = ButtonDefaults.buttonColors(containerColor = QuranPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("إكمال", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 4. Spiritual Additions Header with Islamic geometric ornament character
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "❊ ─── زَادُكَ الرُّوحَانِي اليَوْمِي ─── ❊",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuranPrimary.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Card A: الذكر اليومي المقترح
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranPrimary.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "الذِّكْرُ اليَوْمِي الْمُقْتَرَح",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "﴿ ${dailySpiritualData.zikr} ﴾",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = QuranPrimary,
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "الاستفتاح بالذكر يجلب السكينة والبركة ليومك بالكامل، اضغط على السبحة لتبدأ تسبيحه الآن.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }

                // Card B: دعاء اليوم المتغير
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranAccent.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = QuranAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "دُعَاءُ اليَوْمِ الجَدِيدِ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "« ${dailySpiritualData.dua} »",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = QuranAccent,
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "دعاء المسلم لأمور دينه ومعاشه مستحب مبارك في جميع الأوقات لالتماس رضا الودود.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }

                // Card C: رسالة إيمانية لقلبك
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranSecondary.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mail,
                                    contentDescription = null,
                                    tint = QuranSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "رِسَالَةٌ إِيمَانِيَّةٌ لِقَلْبِكَ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = dailySpiritualData.message,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Right,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 23.sp
                            )
                        }
                    }
                }

                // Card D: حديث نبوي قصير
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranPrimary.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Book,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "حَدِيثٌ نَبَوِيٌّ قَصِيرٌ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = dailySpiritualData.hadith,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 23.sp
                            )
                        }
                    }
                }

                // Card E: فضل الذكر
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranAccent.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = QuranAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "فَضْلُ الذِّكْرِ وَالْمَأْثُورِ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = dailySpiritualData.virtue,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Right,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // Card F: وردك اليوم
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface,
                                            QuranPrimary.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = QuranPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "وِرْدُكَ اليَوْمِيُّ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = dailySpiritualData.wird,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                color = QuranPrimary,
                                modifier = Modifier.fillMaxWidth(),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // 5. Daily Tasbeeh Scoreboard Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(QuranAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = QuranAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = "عدد التسبيحات اليوم",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$totalTasbeehToday تسبيحة",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuranPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            )
                        }
                    }
                }

                // 6. Daily Azkar Notification Alarms Scheduler
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            // Title row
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
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = QuranPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "تنبيهات الأذكار اليومية",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                
                                // Decorative badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(QuranPrimary.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "تنبيه محلي",
                                        color = QuranPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Morning Notification Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "أذكار الصباح 🌅",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "تنبيه يومي: تذكير في $morningTime صباحاً",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                                
                                Switch(
                                    checked = morningEnabled,
                                    onCheckedChange = { checkAndToggle("morning", morningEnabled) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = QuranPrimary,
                                        uncheckedThumbColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        uncheckedTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                                    )
                                )
                            }
                            
                            // Morning Time Selector Controls (if enabled)
                            AnimatedVisibility(visible = morningEnabled) {
                                val currentParts = morningTime.split(":")
                                val morningHour = currentParts.getOrNull(0)?.toIntOrNull() ?: 7
                                val morningMinute = currentParts.getOrNull(1)?.toIntOrNull() ?: 0
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "تعديل وقت الصباح:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Hour decrement/increment
                                        TimeAdjuster(
                                            value = morningHour,
                                            label = "ساعة",
                                            onValueChange = { newHour ->
                                                viewModel.updateMorningTime(context, newHour, morningMinute)
                                            },
                                            range = 0..23
                                        )
                                        
                                        Text(":", fontWeight = FontWeight.Bold, color = QuranPrimary)
                                        
                                        // Minute decrement/increment
                                        TimeAdjuster(
                                            value = morningMinute,
                                            label = "دقيقة",
                                            onValueChange = { newMinute ->
                                                viewModel.updateMorningTime(context, morningHour, newMinute)
                                            },
                                            range = 0..59,
                                            step = 5 // Adjust in steps of 5 for speed
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Evening Notification Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "أذكار المساء 🌇",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "تنبيه يومي: تذكير في $eveningTime مساءً",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                                
                                Switch(
                                    checked = eveningEnabled,
                                    onCheckedChange = { checkAndToggle("evening", eveningEnabled) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = QuranPrimary,
                                        uncheckedThumbColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        uncheckedTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                                    )
                                )
                            }
                            
                            // Evening Time Selector Controls (if enabled)
                            AnimatedVisibility(visible = eveningEnabled) {
                                val currentParts = eveningTime.split(":")
                                val eveningHour = currentParts.getOrNull(0)?.toIntOrNull() ?: 17
                                val eveningMinute = currentParts.getOrNull(1)?.toIntOrNull() ?: 0
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "تعديل وقت المساء:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Hour
                                        TimeAdjuster(
                                            value = eveningHour,
                                            label = "ساعة",
                                            onValueChange = { newHour ->
                                                viewModel.updateEveningTime(context, newHour, eveningMinute)
                                            },
                                            range = 0..23
                                        )
                                        
                                        Text(":", fontWeight = FontWeight.Bold, color = QuranPrimary)
                                        
                                        // Minute
                                        TimeAdjuster(
                                            value = eveningMinute,
                                            label = "دقيقة",
                                            onValueChange = { newMinute ->
                                                viewModel.updateEveningTime(context, eveningHour, newMinute)
                                            },
                                            range = 0..59,
                                            step = 5
                                        )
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
fun TimeAdjuster(
    value: Int,
    label: String,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    step: Int = 1
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Decrement button
        IconButton(
            onClick = {
                val newVal = if (value - step < range.first) range.last - (range.last % step) else value - step
                onValueChange(newVal)
            },
            modifier = Modifier
                .size(28.dp)
                .background(QuranPrimary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "تقليل",
                tint = QuranPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
        
        // Value Text
        Text(
            text = String.format(java.util.Locale.US, "%02d", value),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.Center
        )
        
        // Increment button
        IconButton(
            onClick = {
                val newVal = if (value + step >= range.last + 1) range.first else value + step
                onValueChange(newVal)
            },
            modifier = Modifier
                .size(28.dp)
                .background(QuranPrimary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "زيادة",
                tint = QuranPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun GridItemButton(
    title: String,
    icon: ImageVector,
    tintColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tintColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
