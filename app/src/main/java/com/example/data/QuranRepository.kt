package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class QuranRepository(private val quranDao: QuranDao) {

    private val tasbeehMutex = Mutex()

    val allPreferences: Flow<Map<String, String>> = quranDao.getAllPreferences().map { list ->
        list.associate { it.key to it.value }
    }

    val allTasbeehCounts: Flow<List<TasbeehCount>> = quranDao.getAllTasbeehCounts()

    // Quran verses Room DB caching access methods
    fun getCachedAyahs(surahId: Int): Flow<List<AyahEntity>> = quranDao.getCachedAyahsForSurah(surahId)
    
    suspend fun getCachedAyahsSync(surahId: Int): List<AyahEntity> = quranDao.getCachedAyahsForSurahSync(surahId)
    
    suspend fun insertCachedAyahs(ayahs: List<AyahEntity>) = quranDao.insertAyahs(ayahs)
    
    fun getDownloadedSurahCount(): Flow<Int> = quranDao.getDownloadedSurahCount()
    
    suspend fun getCachedAyahCountForSurah(surahId: Int): Int = quranDao.getCachedAyahCountForSurah(surahId)

    suspend fun savePreference(key: String, value: String) {
        quranDao.insertPreference(AppPreference(key, value))
    }

    suspend fun getPreference(key: String): String? {
        return quranDao.getPreferenceByKey(key)?.value
    }

    suspend fun incrementTasbeeh(zikrName: String): TasbeehCount = tasbeehMutex.withLock {
        val current = quranDao.getTasbeehCount(zikrName)
        val updated = if (current != null) {
            current.copy(
                count = current.count + 1,
                dailyCount = current.dailyCount + 1,
                lastUpdated = System.currentTimeMillis()
            )
        } else {
            TasbeehCount(
                zikrName = zikrName,
                count = 1,
                dailyCount = 1,
                lastUpdated = System.currentTimeMillis()
            )
        }
        quranDao.insertTasbeehCount(updated)
        return@withLock updated
    }

    suspend fun resetTasbeeh(zikrName: String) = tasbeehMutex.withLock {
        val current = quranDao.getTasbeehCount(zikrName)
        val updated = if (current != null) {
            current.copy(
                count = 0,
                lastUpdated = System.currentTimeMillis()
            )
        } else {
            TasbeehCount(
                zikrName = zikrName,
                count = 0,
                dailyCount = 0,
                lastUpdated = System.currentTimeMillis()
            )
        }
        quranDao.insertTasbeehCount(updated)
    }

    suspend fun resetAllTasbeehs() = tasbeehMutex.withLock {
        quranDao.resetAllTasbeehs()
    }
}
