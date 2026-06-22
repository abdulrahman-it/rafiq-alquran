package com.example.data

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface QuranApiService {
    @GET("surah")
    suspend fun getSurahsList(): SurahListResponse

    @GET("surah/{number}")
    suspend fun getSurahDetails(@Path("number") number: Int): SurahDetailsResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        val instance: QuranApiService by lazy {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
            retrofit.create(QuranApiService::class.java)
        }
    }
}

// Retrofit payload models mapped using Moshi standard parsing
data class SurahListResponse(
    val code: Int,
    val status: String,
    val data: List<SurahApiData>
)

data class SurahApiData(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class SurahDetailsResponse(
    val code: Int,
    val status: String,
    val data: SurahDetailsApiData
)

data class SurahDetailsApiData(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val ayahs: List<AyahApiData>
)

data class AyahApiData(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int
)
