package com.example.rubricapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
<<<<<<< HEAD
import com.example.rubricapp.data.ApiClient
import com.example.rubricapp.data.AppDatabase
import com.example.rubricapp.data.Alumno
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.data.EvaluacionRequest
import com.example.rubricapp.data.FeriadoApiClient
import com.example.rubricapp.data.FeriadoDto
import com.example.rubricapp.data.Usuario
import com.example.rubricapp.logic.ValidadorEvaluacion
=======
import com.example.rubricapp.data.AppDatabase
import com.example.rubricapp.data.Usuario
import com.example.rubricapp.data.Alumno
import com.example.rubricapp.data.Evaluacion
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerBaseDatos(application)
    private val dao = db.evaluacionDao()
<<<<<<< HEAD
    private val validador = ValidadorEvaluacion()
=======
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380

    var listaEvaluaciones by mutableStateOf<List<Evaluacion>>(emptyList())
        private set

    // Variable para almacenar el usuario que ha iniciado sesión
    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

<<<<<<< HEAD
    // Estado para la API externa de feriados
    var listaFeriados by mutableStateOf<List<FeriadoDto>>(emptyList())
        private set

    var estadoFeriados by mutableStateOf<String?>(null)
        private set

    fun cargarFeriados(anio: Int = 1) {
        viewModelScope.launch {
            try {
                estadoFeriados = "Cargando referencia externa..."
                val item = FeriadoApiClient.service.obtenerFeriados(1)
                listaFeriados = listOf(item)
                estadoFeriados = null
            } catch (e: Exception) {
                estadoFeriados = "No se pudo cargar API externa: ${e.localizedMessage}"
            }
        }
    }

=======
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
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
<<<<<<< HEAD
        val calificacion = validador.parsearCalificacion(calificacionStr)
        if (!validador.esCalificacionValida(calificacion)) {
=======
        val calificacion = calificacionStr.toDoubleOrNull()
        if (calificacion == null || calificacion < 1.0 || calificacion > 7.0) {
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
            onError("Por favor, ingrese una calificación válida (1.0 a 7.0).")
            return
        }

<<<<<<< HEAD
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
=======
        viewModelScope.launch {
            try {
                val nuevoAlumno = Alumno(nombre = nombreAlumno)
                val alumnoId = db.evaluacionDao().registrarAlumno(nuevoAlumno)

                val nuevaEvaluacion = Evaluacion(
                    nombreAlumno = nombreAlumno,
                    calificacion = calificacionStr.toDoubleOrNull() ?: 0.0,
                    comentarios = comentarios
                )
                db.evaluacionDao().registrarEvaluacion(nuevaEvaluacion)
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
                onExito()
            } catch (e: Exception) {
                onError("Error al guardar: ${e.localizedMessage}")
            }
        }
    }

<<<<<<< HEAD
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
=======
    fun cargarEvaluaciones() {
        viewModelScope.launch {
            listaEvaluaciones = dao.obtenerTodasEvaluaciones()
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
        }
    }

    fun eliminarEvaluacion(evaluacion: Evaluacion) {
        viewModelScope.launch {
<<<<<<< HEAD
            try {
                if (evaluacion.id > 0) {
                    ApiClient.evaluacionService.eliminarEvaluacion(evaluacion.id)
                }
                dao.eliminarEvaluacion(evaluacion)
                cargarEvaluaciones()
            } catch (e: Exception) {
                e.printStackTrace()
            }
=======
            dao.eliminarEvaluacion(evaluacion)
            cargarEvaluaciones()
>>>>>>> c08950cc82cdee04403b269cb10a6d85eedb9380
        }
    }
}