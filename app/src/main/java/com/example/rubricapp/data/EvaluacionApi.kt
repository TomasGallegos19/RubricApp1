package com.example.rubricapp.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class EvaluacionRequest(
    val nombreAlumno: String,
    val calificacion: Double,
    val comentarios: String
)

data class EvaluacionRemotaDto(
    val id: Int = 0,
    val nombreAlumno: String = "",
    val calificacion: Double = 1.0,
    val comentarios: String = ""
) {
    fun aEntidadLocal(): Evaluacion {
        return Evaluacion(
            id = id,
            nombreAlumno = nombreAlumno,
            calificacion = calificacion,
            comentarios = comentarios,
            sincronizado = true
        )
    }
}

interface EvaluacionApiService {
    @GET("api/v1/evaluaciones")
    suspend fun obtenerEvaluaciones(): List<EvaluacionRemotaDto>

    @POST("api/v1/evaluaciones")
    suspend fun crearEvaluacion(@Body evaluacion: EvaluacionRequest): EvaluacionRemotaDto

    @PUT("api/v1/evaluaciones/{id}")
    suspend fun actualizarEvaluacion(
        @Path("id") id: Int,
        @Body evaluacion: EvaluacionRequest
    ): EvaluacionRemotaDto

    @DELETE("api/v1/evaluaciones/{id}")
    suspend fun eliminarEvaluacion(@Path("id") id: Int)
}

object ApiClient {
    private const val BASE_URL = "https://rubricapp-backend.onrender.com/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    val evaluacionService: EvaluacionApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EvaluacionApiService::class.java)
    }
}