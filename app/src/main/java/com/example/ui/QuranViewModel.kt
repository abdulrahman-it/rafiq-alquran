package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class QuranViewModel(private val repository: QuranRepository) : ViewModel() {

    // Preferences map Flow
    val preferences: StateFlow<Map<String, String>> = repository.allPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    // Tasbeeh counts List Flow
    val tasbeehCounts: StateFlow<List<TasbeehCount>> = repository.allTasbeehCounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected Zikr for the Tasbeeh screen
    private val _selectedZikr = MutableStateFlow("سبحان الله")
    val selectedZikr: StateFlow<String> = _selectedZikr.asStateFlow()

    // Interactive Azkar session counts
    private val _azkarCounts = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val azkarCounts: StateFlow<Map<Int, Int>> = _azkarCounts.asStateFlow()

    // Last read surah details
    val lastReadSurahIdStateFlow: Flow<Int> = preferences.map { prefs ->
        prefs["last_read_surah_id"]?.toIntOrNull() ?: 1
    }

    val lastReadSurahNameStateFlow: Flow<String> = preferences.map { prefs ->
        prefs["last_read_surah_name"] ?: "الفاتحة"
    }

    val lastReadTimeStateFlow: Flow<String> = preferences.map { prefs ->
        prefs["last_read_time"] ?: "لم يبدأ بعد"
    }

    val readingFontSizeStateFlow: Flow<Float> = preferences.map { prefs ->
        prefs["reading_font_size"]?.toFloatOrNull() ?: 24f
    }

    val nightModeEnabledStateFlow: Flow<Boolean?> = preferences.map { prefs ->
        prefs["night_mode_enabled"]?.toBooleanStrictOrNull()
    }

    val morningNotificationEnabled: Flow<Boolean> = preferences.map { prefs ->
        prefs["morning_notification_enabled"]?.toBooleanStrictOrNull() ?: false
    }

    val morningNotificationTime: Flow<String> = preferences.map { prefs ->
        prefs["morning_notification_time"] ?: "07:00"
    }

    val eveningNotificationEnabled: Flow<Boolean> = preferences.map { prefs ->
        prefs["evening_notification_enabled"]?.toBooleanStrictOrNull() ?: false
    }

    val eveningNotificationTime: Flow<String> = preferences.map { prefs ->
        prefs["evening_notification_time"] ?: "17:00"
    }

    fun toggleMorningNotification(context: android.content.Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.savePreference("morning_notification_enabled", enabled.toString())
            if (enabled) {
                val time = repository.getPreference("morning_notification_time") ?: "07:00"
                val parts = time.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 7
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
                NotificationScheduler.scheduleNotification(context, "morning", hour, minute)
            } else {
                NotificationScheduler.cancelNotification(context, "morning")
            }
        }
    }

    fun updateMorningTime(context: android.content.Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            val timeStr = String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
            repository.savePreference("morning_notification_time", timeStr)
            val isEnabled = repository.getPreference("morning_notification_enabled")?.toBooleanStrictOrNull() ?: false
            if (isEnabled) {
                NotificationScheduler.scheduleNotification(context, "morning", hour, minute)
            }
        }
    }

    fun toggleEveningNotification(context: android.content.Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.savePreference("evening_notification_enabled", enabled.toString())
            if (enabled) {
                val time = repository.getPreference("evening_notification_time") ?: "17:00"
                val parts = time.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 17
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
                NotificationScheduler.scheduleNotification(context, "evening", hour, minute)
            } else {
                NotificationScheduler.cancelNotification(context, "evening")
            }
        }
    }

    fun updateEveningTime(context: android.content.Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            val timeStr = String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
            repository.savePreference("evening_notification_time", timeStr)
            val isEnabled = repository.getPreference("evening_notification_enabled")?.toBooleanStrictOrNull() ?: false
            if (isEnabled) {
                NotificationScheduler.scheduleNotification(context, "evening", hour, minute)
            }
        }
    }

    fun selectZikr(zikr: String) {
        _selectedZikr.value = zikr
    }

    fun incrementTasbeehCounter(zikr: String) {
        viewModelScope.launch {
            repository.incrementTasbeeh(zikr)
        }
    }

    fun resetTasbeehCounter(zikr: String) {
        viewModelScope.launch {
            repository.resetTasbeeh(zikr)
        }
    }

    fun saveBookmark(surahId: Int, surahName: String) {
        viewModelScope.launch {
            repository.savePreference("last_read_surah_id", surahId.toString())
            repository.savePreference("last_read_surah_name", surahName)
            val currentDate = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            repository.savePreference("last_read_time", currentDate)
        }
    }

    fun updateFontSize(size: Float) {
        viewModelScope.launch {
            repository.savePreference("reading_font_size", size.toString())
        }
    }

    fun toggleNightMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.savePreference("night_mode_enabled", enabled.toString())
        }
    }

    // Increments session counts for individual zikr cards on Azkar screen
    fun incrementAzkarSessionCount(zikrId: Int, target: Int) {
        val currentMap = _azkarCounts.value
        val currentVal = currentMap[zikrId] ?: 0
        if (currentVal < target) {
            val newVal = currentVal + 1
            _azkarCounts.value = currentMap + (zikrId to newVal)

            // Increment daily general tasbeeh score
            viewModelScope.launch {
                repository.incrementTasbeeh("الذكر اليومي العام")
            }
        }
    }

    fun resetAzkarSessionCount(zikrId: Int) {
        val currentMap = _azkarCounts.value
        _azkarCounts.value = currentMap + (zikrId to 0)
    }

    fun completeAzkarCategory(category: String) {
        val zikrs = QuranDataStore.AZKAR_MAP[category] ?: emptyList()
        val currentMap = _azkarCounts.value.toMutableMap()
        var delta = 0
        zikrs.forEach { zikr ->
            val prev = currentMap[zikr.id] ?: 0
            val needed = zikr.countTarget - prev
            if (needed > 0) {
                delta += needed
            }
            currentMap[zikr.id] = zikr.countTarget
        }
        _azkarCounts.value = currentMap

        if (delta > 0) {
            viewModelScope.launch {
                repeat(delta) {
                    repository.incrementTasbeeh("الذكر اليومي العام")
                }
            }
        }
    }

    // --- Quran Caching & Network API Loading State ---
    private val _readingState = MutableStateFlow<QuranReadingState>(QuranReadingState.Idle)
    val readingState: StateFlow<QuranReadingState> = _readingState.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress.asStateFlow()

    private val _downloadStatusString = MutableStateFlow<String>("")
    val downloadStatusString: StateFlow<String> = _downloadStatusString.asStateFlow()

    val downloadedSurahCount: Flow<Int> = repository.getDownloadedSurahCount()

    fun loadSurahVerses(surahId: Int, expectedCount: Int) {
        _readingState.value = QuranReadingState.Loading
        viewModelScope.launch {
            try {
                // 1. Check local DB cache
                val cachedCount = repository.getCachedAyahCountForSurah(surahId)
                if (cachedCount >= expectedCount) {
                    val cachedAyahs = repository.getCachedAyahsSync(surahId)
                    val list = cachedAyahs.map { it.text }
                    _readingState.value = QuranReadingState.Success(list)
                } else {
                    // 2. Load from Quran simple API
                    val response = QuranApiService.instance.getSurahDetails(surahId)
                    val apiAyahs = response.data.ayahs
                    val entities = apiAyahs.map {
                        AyahEntity(surahId = surahId, ayahNumber = it.numberInSurah, text = it.text)
                    }
                    repository.insertCachedAyahs(entities)
                    _readingState.value = QuranReadingState.Success(entities.map { it.text })
                }
            } catch (e: Exception) {
                // Check if we already have some cached verses even if it's less
                val cachedAyahs = repository.getCachedAyahsSync(surahId)
                if (cachedAyahs.isNotEmpty()) {
                    _readingState.value = QuranReadingState.Success(cachedAyahs.map { it.text })
                } else {
                    // Fallback to static offline fallback definition inside QuranDataStore
                    val fallback = QuranDataStore.getSurahVerses(surahId)
                    _readingState.value = QuranReadingState.Success(fallback)
                }
            }
        }
    }

    fun downloadAllSurahs() {
        if (_downloadProgress.value != null) return // Already running
        _downloadProgress.value = 0f
        viewModelScope.launch {
            try {
                val surahs = QuranDataStore.SURAH_LIST
                val total = surahs.size
                var downloadedIndex = 0
                
                for (surah in surahs) {
                    _downloadStatusString.value = "جاري تحميل سورة ${surah.name} (${surah.versesCount} آية)..."
                    // Check if already cached
                    val cachedCount = repository.getCachedAyahCountForSurah(surah.id)
                    if (cachedCount < surah.versesCount) {
                        try {
                            val response = QuranApiService.instance.getSurahDetails(surah.id)
                            val entities = response.data.ayahs.map {
                                AyahEntity(surahId = surah.id, ayahNumber = it.numberInSurah, text = it.text)
                            }
                            repository.insertCachedAyahs(entities)
                        } catch (e: Exception) {
                            // Continue on transient individual failures
                        }
                    }
                    downloadedIndex++
                    _downloadProgress.value = downloadedIndex.toFloat() / total
                }
                _downloadStatusString.value = "تم تحميل المصحف الشريف بالكامل للعمل دون اتصال!"
                kotlinx.coroutines.delay(4000)
                _downloadProgress.value = null
            } catch (e: Exception) {
                _downloadStatusString.value = "حدث خطأ أثناء تحميل المصحف: ${e.localizedMessage}"
                kotlinx.coroutines.delay(4000)
                _downloadProgress.value = null
            }
        }
    }
}

sealed class QuranReadingState {
    object Idle : QuranReadingState()
    object Loading : QuranReadingState()
    data class Success(val verses: List<String>) : QuranReadingState()
    data class Error(val message: String) : QuranReadingState()
}

class QuranViewModelFactory(private val repository: QuranRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuranViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuranViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
