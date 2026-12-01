package com.example.rubricapp.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class FeriadoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val nombre: String,
    @SerializedName("body") val fecha: String
)

interface FeriadoApiService {
    @GET("posts/{id}")
    suspend fun obtenerFeriados(@Path("id") id: Int = 1): FeriadoDto
}

object FeriadoApiClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val service: FeriadoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadoApiService::class.java)
    }
}