package com.example.rubricapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlin.jvm.JvmSuppressWildcards

data class RubricaCompleta(
    @Embedded val rubrica: Rubrica,
    @Relation(
        parentColumn = "id",
        entityColumn = "rubricaId"
    )
    val criterios: List<CriterioRubrica>,
    @Relation(
        parentColumn = "id",
        entityColumn = "rubricaId"
    )
    val niveles: List<NivelRubrica>
)

@Dao
@JvmSuppressWildcards
interface EvaluacionDao {

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND contrasena = :contrasena")
    suspend fun login(correo: String, contrasena: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarUsuarioPorCorreo(correo: String): Usuario?

    @Insert
    suspend fun registrarUsuario(usuario: Usuario): Long

    @Update
    suspend fun actualizarUsuario(usuario: Usuario): Int

    @Insert
    suspend fun registrarAlumno(alumno: Alumno): Long

    @Query("SELECT * FROM alumnos ORDER BY nombre ASC")
    suspend fun obtenerTodosAlumnos(): List<Alumno>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRubrica(rubrica: Rubrica): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCriterios(criterios: List<CriterioRubrica>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarNiveles(niveles: List<NivelRubrica>)

    @Transaction
    suspend fun guardarRubricaCompleta(
        rubrica: Rubrica,
        criterios: List<CriterioRubrica>,
        niveles: List<NivelRubrica>
    ): Long {
        val rubricaId = insertarRubrica(rubrica).toInt()
        val criteriosConId = criterios.map { it.copy(rubricaId = rubricaId) }
        val nivelesConId = niveles.map { it.copy(rubricaId = rubricaId) }
        insertarCriterios(criteriosConId)
        insertarNiveles(nivelesConId)
        return rubricaId.toLong()
    }

    @Transaction
    @Query("SELECT * FROM rubricas ORDER BY id DESC")
    suspend fun obtenerTodasRubricasCompletas(): List<RubricaCompleta>

    @Transaction
    @Query("SELECT * FROM rubricas WHERE id = :rubricaId")
    suspend fun obtenerRubricaCompletaPorId(rubricaId: Int): RubricaCompleta?

    @Delete
    suspend fun eliminarRubrica(rubrica: Rubrica): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarEvaluacion(evaluacion: Evaluacion): Long

    @Query("SELECT * FROM evaluaciones ORDER BY fechaCreacion DESC")
    suspend fun obtenerTodasEvaluaciones(): List<Evaluacion>

    @Query("SELECT * FROM evaluaciones WHERE sincronizado = 0")
    suspend fun obtenerEvaluacionesPendientesSync(): List<Evaluacion>

    @Query("UPDATE evaluaciones SET sincronizado = 1 WHERE id = :evaluacionId")
    suspend fun marcarComoSincronizada(evaluacionId: Int)

    @Delete
    suspend fun eliminarEvaluacion(evaluacion: Evaluacion): Int

    @Query(
        "DELETE FROM evaluaciones WHERE nombreAlumno = :nombreAlumno " +
                "AND calificacion = :calificacion AND comentarios = :comentarios"
    )
    suspend fun eliminarEvaluacionPorContenido(
        nombreAlumno: String,
        calificacion: Double,
        comentarios: String
    ): Int
}