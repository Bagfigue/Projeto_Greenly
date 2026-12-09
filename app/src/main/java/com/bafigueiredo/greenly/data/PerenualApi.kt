package com.bafigueiredo.greenly.data

import com.bafigueiredo.greenly.BuildConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class PerenualImage(
    @SerialName("original_url") val originalUrl: String? = null,
    @SerialName("regular_url") val regularUrl: String? = null,
    @SerialName("medium_url") val mediumUrl: String? = null,
    val thumbnail: String? = null
)

@Serializable
data class SpeciesDto(
    val id: Int,
    @SerialName("common_name") val commonName: String? = null,
    @SerialName("scientific_name") val scientificNames: List<String> = emptyList(),
    val family: String? = null,
    val origin: List<String> = emptyList(),
    val cycle: String? = null,
    val watering: String? = null,
    val sunlight: List<String> = emptyList(),
    val description: String? = null,
    @SerialName("default_image") val defaultImage: PerenualImage? = null
)

@Serializable
data class SpeciesListResponse(
    val data: List<SpeciesDto> = emptyList(),
    @SerialName("current_page") val currentPage: Int? = null,
    @SerialName("last_page") val lastPage: Int? = null
)

interface PerenualApi {
    @GET("api/v2/species-list")
    suspend fun searchSpecies(
        @Query("key") apiKey: String,
        @Query("q") query: String,
        @Query("page") page: Int = 1
    ): SpeciesListResponse

    @GET("api/v2/species/details/{id}")
    suspend fun speciesDetails(
        @Path("id") id: Int,
        @Query("key") apiKey: String
    ): SpeciesDto
}

object PerenualClient {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }
    val api: PerenualApi = Retrofit.Builder()
        .baseUrl("https://perenual.com/")
        .client(OkHttpClient.Builder().build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(PerenualApi::class.java)

    val apiKey: String get() = BuildConfig.PERENUAL_API_KEY
}