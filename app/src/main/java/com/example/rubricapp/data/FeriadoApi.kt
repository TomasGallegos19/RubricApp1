package com.example.rubricapp.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class FeriadoDto(
    val id: Int = 0,
    @SerializedName("localName") val nombre: String,
    @SerializedName("date") val fecha: String
)

interface FeriadoApiService {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(@Path("anio") anio: Int = 2026): List<FeriadoDto>
}

object FeriadoApiClient {
    private const val BASE_URL = "https://date.nager.at/"

    val service: FeriadoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadoApiService::class.java)
    }
}