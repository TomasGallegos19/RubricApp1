package com.example.rubricapp.data

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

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

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    val service: FeriadoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadoApiService::class.java)
    }

    val feriadosOfflineChile2026: List<FeriadoDto> = listOf(
        FeriadoDto(1, "Año Nuevo", "2026-01-01"),
        FeriadoDto(2, "Viernes Santo", "2026-04-03"),
        FeriadoDto(3, "Sábado Santo", "2026-04-04"),
        FeriadoDto(4, "Día del Trabajo", "2026-05-01"),
        FeriadoDto(5, "Día de las Glorias Navales", "2026-05-21"),
        FeriadoDto(6, "Día Nacional de los Pueblos Indígenas", "2026-06-21"),
        FeriadoDto(7, "San Pedro y San Pablo", "2026-06-29"),
        FeriadoDto(8, "Día de la Virgen del Carmen", "2026-07-16"),
        FeriadoDto(9, "Asunción de la Virgen", "2026-08-15"),
        FeriadoDto(10, "Independencia Nacional", "2026-09-18"),
        FeriadoDto(11, "Día de las Glorias del Ejército", "2026-09-19"),
        FeriadoDto(12, "Encuentro de Dos Mundos", "2026-10-12"),
        FeriadoDto(13, "Día de las Iglesias Evangélicas y Protestantes", "2026-10-31"),
        FeriadoDto(14, "Día de Todos los Santos", "2026-11-01"),
        FeriadoDto(15, "Inmaculada Concepción", "2026-12-08"),
        FeriadoDto(16, "Navidad", "2026-12-25")
    )
}