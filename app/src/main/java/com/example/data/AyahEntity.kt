package com.example.data

import androidx.room.Entity

@Entity(tableName = "cached_ayahs", primaryKeys = ["surahId", "ayahNumber"])
data class AyahEntity(
    val surahId: Int,
    val ayahNumber: Int,
    val text: String
)
