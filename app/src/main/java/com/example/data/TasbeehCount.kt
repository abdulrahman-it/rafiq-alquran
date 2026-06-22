package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasbeeh_counts")
data class TasbeehCount(
    @PrimaryKey val zikrName: String,
    val count: Int,
    val dailyCount: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)
