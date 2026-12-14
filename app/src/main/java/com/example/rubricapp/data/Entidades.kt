package com.example.rubricapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: String,
    val tituloAcademico: String? = null,
    val profesion: String? = null,
    val telefono: String? = null
)

@Entity(tableName = "alumnos")
data class Alumno(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String
)

@Entity(tableName = "rubricas")
data class Rubrica(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val descripcion: String = "",
    val exigencia: Double = 0.60,
    val docenteId: Int? = null
)


@Entity(
    tableName = "criterios_rubrica",
    foreignKeys = [
        ForeignKey(
            entity = Rubrica::class,
            parentColumns = ["id"],
            childColumns = ["rubricaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["rubricaId"])]
)
data class CriterioRubrica(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rubricaId: Int,
    val nombre: String,
    val puntajeMaximo: Double = 5.0
)

@Entity(
    tableName = "niveles_rubrica",
    foreignKeys = [
        ForeignKey(
            entity = Rubrica::class,
            parentColumns = ["id"],
            childColumns = ["rubricaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["rubricaId"])]
)
data class NivelRubrica(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rubricaId: Int,
    val etiqueta: String,
    val puntos: Double
)

@Entity(tableName = "evaluaciones")
data class Evaluacion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreAlumno: String,
    val calificacion: Double,
    val comentarios: String,
    val archivoNombre: String? = null,
    val archivoRuta: String? = null,
    val rubricaId: Int? = null,
    val puntajeObtenido: Double? = null,
    val puntajeTotal: Double? = null,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false
)