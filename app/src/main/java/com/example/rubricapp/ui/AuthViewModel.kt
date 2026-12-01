package com.example.rubricapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.rubricapp.data.ApiClient
import com.example.rubricapp.data.AppDatabase
import com.example.rubricapp.data.Alumno
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.data.EvaluacionRequest
import com.example.rubricapp.data.FeriadoApiClient
import com.example.rubricapp.data.FeriadoDto
import com.example.rubricapp.data.Usuario
import com.example.rubricapp.logic.ValidadorEvaluacion
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerBaseDatos(application)
    private val dao = db.evaluacionDao()
    private val validador = ValidadorEvaluacion()

    var listaEvaluaciones by mutableStateOf<List<Evaluacion>>(emptyList())
        private set

    // Variable para almacenar el usuario que ha iniciado sesión
    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    // Estado para la API externa de feriados
    var listaFeriados by mutableStateOf<List<FeriadoDto>>(emptyList())
        private set

    var estadoFeriados by mutableStateOf<String?>(null)
        private set

    fun cargarFeriados(anio: Int = 2026) {
        viewModelScope.launch {
            try {
                estadoFeriados = "Cargando feriados..."
                val hoy = java.time.LocalDate.now().toString() // Formato "YYYY-MM-DD"
                val feriadosAnio = FeriadoApiClient.service.obtenerFeriados(anio)
                val proximos = feriadosAnio.filter { it.fecha >= hoy }

                listaFeriados = if (proximos.isNotEmpty()) {
                    proximos.take(3)
                } else {
                    FeriadoApiClient.service.obtenerFeriados(anio + 1).take(3)
                }
                estadoFeriados = null
            } catch (e: Exception) {
                estadoFeriados = "No se pudo cargar API externa: ${e.localizedMessage}"
            }
        }
    }

    fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: String,
        tituloAcademico: String,
        profesion: String,
        telefono: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val nuevoUsuario = Usuario(
                    nombre = nombre,
                    correo = correo,
                    contrasena = contrasena,
                    rol = rol,
                    tituloAcademico = if (rol == "Docente") tituloAcademico else null,
                    profesion = if (rol == "Instructor") profesion else null,
                    telefono = if (rol == "Instructor") telefono else null
                )

                dao.registrarUsuario(nuevoUsuario)
                onExito()
            } catch (e: Exception) {
                onError("Error al registrar: ${e.localizedMessage}")
            }
        }
    }

    fun actualizarDatosUsuario(
        nombre: String,
        correo: String,
        tituloAcademico: String,
        profesion: String,
        telefono: String,
        onExito: () -> Unit
    ) {
        val usuarioActualizado = usuarioActual?.copy(
            nombre = nombre,
            correo = correo,
            tituloAcademico = tituloAcademico,
            profesion = profesion,
            telefono = telefono
        )

        if (usuarioActualizado != null) {
            viewModelScope.launch {
                try {
                    db.evaluacionDao().actualizarUsuario(usuarioActualizado)
                    usuarioActual = usuarioActualizado
                    onExito()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        onExito: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {
            val usuario = dao.login(correo, contrasena)
            if (usuario != null) {
                usuarioActual = usuario
                onExito()
            } else {
                onError()
            }
        }
    }

    fun guardarEvaluacion(
        nombreAlumno: String,
        calificacionStr: String,
        comentarios: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val calificacion = validador.parsearCalificacion(calificacionStr)
        if (!validador.esCalificacionValida(calificacion)) {
            onError("Por favor, ingrese una calificación válida (1.0 a 7.0).")
            return
        }

        val notaFinal = calificacion ?: 0.0

        viewModelScope.launch {
            try {
                val nuevoAlumno = Alumno(nombre = nombreAlumno)
                db.evaluacionDao().registrarAlumno(nuevoAlumno)

                val creadaRemota = ApiClient.evaluacionService.crearEvaluacion(
                    EvaluacionRequest(
                        nombreAlumno = nombreAlumno,
                        calificacion = notaFinal,
                        comentarios = comentarios
                    )
                )

                db.evaluacionDao().registrarEvaluacion(creadaRemota)
                cargarEvaluaciones()
                onExito()
            } catch (e: Exception) {
                onError("Error al guardar: ${e.localizedMessage}")
            }
        }
    }

    fun editarEvaluacion(
        evaluacion: Evaluacion,
        nombreAlumno: String,
        calificacionStr: String,
        comentarios: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val calificacion = validador.parsearCalificacion(calificacionStr)
        if (!validador.esCalificacionValida(calificacion)) {
            onError("Por favor, ingrese una calificación válida (1.0 a 7.0).")
            return
        }

        val notaFinal = calificacion ?: 0.0

        viewModelScope.launch {
            try {
                val actualizadaRemota = ApiClient.evaluacionService.actualizarEvaluacion(
                    id = evaluacion.id,
                    evaluacion = EvaluacionRequest(
                        nombreAlumno = nombreAlumno,
                        calificacion = notaFinal,
                        comentarios = comentarios
                    )
                )

                db.evaluacionDao().registrarEvaluacion(actualizadaRemota)
                cargarEvaluaciones()
                onExito()
            } catch (e: Exception) {
                onError("Error al editar: ${e.localizedMessage}")
            }
        }
    }

    fun cargarEvaluaciones() {
        viewModelScope.launch {
            try {
                listaEvaluaciones = ApiClient.evaluacionService.obtenerEvaluaciones()
            } catch (e: Exception) {
                listaEvaluaciones = dao.obtenerTodasEvaluaciones()
            }
        }
    }

    fun eliminarEvaluacion(evaluacion: Evaluacion) {
        viewModelScope.launch {
            try {
                if (evaluacion.id > 0) {
                    ApiClient.evaluacionService.eliminarEvaluacion(evaluacion.id)
                }
                dao.eliminarEvaluacion(evaluacion)
                cargarEvaluaciones()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}