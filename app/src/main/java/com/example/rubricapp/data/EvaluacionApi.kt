package com.example.rubricapp.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class EvaluacionRequest(
    val nombreAlumno: String,
    val calificacion: Double,
    val comentarios: String
)

interface EvaluacionApiService {
    @GET("api/v1/evaluaciones")
    suspend fun obtenerEvaluaciones(): List<Evaluacion>

    @POST("api/v1/evaluaciones")
    suspend fun crearEvaluacion(@Body evaluacion: EvaluacionRequest): Evaluacion

    @PUT("api/v1/evaluaciones/{id}")
    suspend fun actualizarEvaluacion(
        @Path("id") id: Int,
        @Body evaluacion: EvaluacionRequest
    ): Evaluacion

    @DELETE("api/v1/evaluaciones/{id}")
    suspend fun eliminarEvaluacion(@Path("id") id: Int)
}

object ApiClient {
    private const val BASE_URL = "https://rubricapp-backend.onrender.com/"

    val evaluacionService: EvaluacionApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EvaluacionApiService::class.java)
    }
}