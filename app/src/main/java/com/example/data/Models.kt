package com.example.data

data class Surah(
    val id: Int,
    val name: String,
    val type: String, // مكية / مدنية
    val versesCount: Int,
    val rukuCount: Int
)

data class Zikr(
    val id: Int,
    val text: String,
    val description: String = "",
    val countTarget: Int
)

data class Dua(
    val id: Int,
    val text: String,
    val source: String = "",
    val category: String
)
