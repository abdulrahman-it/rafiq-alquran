package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM app_preferences")
    fun getAllPreferences(): Flow<List<AppPreference>>

    @Query("SELECT * FROM app_preferences WHERE `key` = :key LIMIT 1")
    suspend fun getPreferenceByKey(key: String): AppPreference?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreference(preference: AppPreference)

    @Query("SELECT * FROM tasbeeh_counts")
    fun getAllTasbeehCounts(): Flow<List<TasbeehCount>>

    @Query("SELECT * FROM tasbeeh_counts WHERE zikrName = :zikrName LIMIT 1")
    suspend fun getTasbeehCount(zikrName: String): TasbeehCount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbeehCount(tasbeehCount: TasbeehCount)

    @Query("UPDATE tasbeeh_counts SET count = 0, dailyCount = 0")
    suspend fun resetAllTasbeehs()

    @Query("SELECT * FROM cached_ayahs WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    fun getCachedAyahsForSurah(surahId: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM cached_ayahs WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    suspend fun getCachedAyahsForSurahSync(surahId: Int): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Query("SELECT COUNT(DISTINCT surahId) FROM cached_ayahs")
    fun getDownloadedSurahCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cached_ayahs WHERE surahId = :surahId")
    suspend fun getCachedAyahCountForSurah(surahId: Int): Int
}
