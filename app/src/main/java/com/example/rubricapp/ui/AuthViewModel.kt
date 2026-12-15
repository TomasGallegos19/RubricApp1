package com.example.rubricapp.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rubricapp.data.Alumno
import com.example.rubricapp.data.ApiClient
import com.example.rubricapp.data.AppDatabase
import com.example.rubricapp.data.CriterioRubrica
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.data.EvaluacionRequest
import com.example.rubricapp.data.FeriadoApiClient
import com.example.rubricapp.data.FeriadoDto
import com.example.rubricapp.data.NivelRubrica
import com.example.rubricapp.data.Rubrica
import com.example.rubricapp.data.RubricaCompleta
import com.example.rubricapp.data.Usuario
import com.example.rubricapp.logic.ValidadorEvaluacion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerBaseDatos(application)
    private val dao = db.evaluacionDao()
    private val validador = ValidadorEvaluacion()

    var listaEvaluaciones by mutableStateOf<List<Evaluacion>>(emptyList())
        private set

    var listaRubricas by mutableStateOf<List<RubricaCompleta>>(emptyList())
        private set

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    var listaFeriados by mutableStateOf<List<FeriadoDto>>(emptyList())
        private set

    var estadoFeriados by mutableStateOf<String?>(null)
        private set

    var modoOfflineActivo by mutableStateOf(false)
        private set

    init {
        cargarRubricas()
    }

    fun cargarFeriados(anio: Int = 2026) {
        viewModelScope.launch {
            val hoy = java.time.LocalDate.now().toString()
            try {
                estadoFeriados = "Cargando feriados..."
                val feriadosAnio = FeriadoApiClient.service.obtenerFeriados(anio)
                val proximos = feriadosAnio.filter { it.fecha >= hoy }

                listaFeriados = if (proximos.isNotEmpty()) {
                    proximos.take(3)
                } else {
                    FeriadoApiClient.service.obtenerFeriados(anio + 1).take(3)
                }
                estadoFeriados = null
            } catch (e: Exception) {
                val proximosLocales = FeriadoApiClient.feriadosOfflineChile2026.filter { it.fecha >= hoy }
                listaFeriados = proximosLocales.take(3)
                estadoFeriados = null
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
                val existente = dao.buscarUsuarioPorCorreo(correo)
                if (existente != null) {
                    onError("Este correo ya está registrado localmente.")
                    return@launch
                }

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
                    dao.actualizarUsuario(usuarioActualizado)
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
                cargarRubricas()
                cargarEvaluaciones()
                onExito()
            } else {
                onError()
            }
        }
    }

    fun cargarRubricas() {
        viewModelScope.launch {
            listaRubricas = dao.obtenerTodasRubricasCompletas()
        }
    }

    fun crearRubrica(
        titulo: String,
        descripcion: String,
        exigenciaPorcentaje: Int = 60,
        nombresCriterios: List<String>,
        niveles: List<Pair<String, Double>>,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val criteriosLimpios = nombresCriterios.map { it.trim() }.filter { it.isNotEmpty() }
        val nivelesLimpios = niveles.filter { it.first.trim().isNotEmpty() }

        if (!validador.esRubricaValida(titulo, criteriosLimpios.size, nivelesLimpios.size)) {
            onError("Ingresa un título, al menos 1 criterio y al menos 2 niveles de puntaje.")
            return
        }

        val puntajeMaximoNivel = nivelesLimpios.maxOfOrNull { it.second } ?: 5.0

        viewModelScope.launch {
            try {
                val nuevaRubrica = Rubrica(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    exigencia = (exigenciaPorcentaje.coerceIn(10, 90)) / 100.0,
                    docenteId = usuarioActual?.id
                )

                val listaCriterios = criteriosLimpios.map { nombreCrit ->
                    CriterioRubrica(
                        rubricaId = 0,
                        nombre = nombreCrit,
                        puntajeMaximo = puntajeMaximoNivel
                    )
                }

                val listaNiveles = nivelesLimpios.map { (etiqueta, pts) ->
                    NivelRubrica(
                        rubricaId = 0,
                        etiqueta = etiqueta.trim(),
                        puntos = pts
                    )
                }

                dao.guardarRubricaCompleta(nuevaRubrica, listaCriterios, listaNiveles)
                cargarRubricas()
                onExito()
            } catch (e: Exception) {
                onError("No se pudo guardar la rúbrica: ${e.localizedMessage}")
            }
        }
    }

    fun eliminarRubrica(rubrica: Rubrica) {
        viewModelScope.launch {
            dao.eliminarRubrica(rubrica)
            cargarRubricas()
        }
    }

    fun calcularNotaPreviewRubrica(
        puntajeObtenido: Double,
        puntajeTotal: Double,
        exigencia: Double = 0.60
    ): Double {
        return validador.calcularNotaDesdePuntaje(puntajeObtenido, puntajeTotal, exigencia)
    }

    private suspend fun copiarAdjuntoAInterno(context: Context, uri: Uri): Pair<String, String> =
        withContext(Dispatchers.IO) {
            var nombreOriginal = "adjunto_${System.currentTimeMillis()}"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) {
                    nombreOriginal = cursor.getString(idx)
                }
            }

            val carpeta = File(context.filesDir, "evaluaciones_adjuntos").apply {
                if (!exists()) mkdirs()
            }
            val destino = File(carpeta, "${System.currentTimeMillis()}_$nombreOriginal")

            context.contentResolver.openInputStream(uri)?.use { input ->
                destino.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("No se pudo leer el archivo seleccionado.")

            nombreOriginal to destino.absolutePath
        }

    fun guardarEvaluacion(
        nombreAlumno: String,
        calificacionStr: String,
        comentarios: String,
        rubricaId: Int? = null,
        puntajeObtenido: Double? = null,
        puntajeTotal: Double? = null,
        context: Context? = null,
        archivoUri: Uri? = null,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val calificacion = validador.parsearCalificacion(calificacionStr)
        if (!validador.esCalificacionValida(calificacion)) {
            onError("Por favor, ingrese una calificación válida (1.0 a 7.0).")
            return
        }

        val notaFinal = calificacion ?: 1.0

        viewModelScope.launch {
            try {
                val adjunto = if (context != null && archivoUri != null) {
                    copiarAdjuntoAInterno(context, archivoUri)
                } else null

                dao.registrarAlumno(Alumno(nombre = nombreAlumno.trim()))

                val evaluacionLocal = Evaluacion(
                    nombreAlumno = nombreAlumno.trim(),
                    calificacion = notaFinal,
                    comentarios = comentarios.trim(),
                    archivoNombre = adjunto?.first,
                    archivoRuta = adjunto?.second,
                    rubricaId = rubricaId,
                    puntajeObtenido = puntajeObtenido,
                    puntajeTotal = puntajeTotal,
                    sincronizado = false
                )

                val idLocal = dao.registrarEvaluacion(evaluacionLocal).toInt()

                try {
                    ApiClient.evaluacionService.crearEvaluacion(
                        EvaluacionRequest(
                            nombreAlumno = nombreAlumno.trim(),
                            calificacion = notaFinal,
                            comentarios = comentarios.trim()
                        )
                    )
                    dao.marcarComoSincronizada(idLocal)
                    modoOfflineActivo = false
                } catch (_: Exception) {
                    modoOfflineActivo = true
                }

                cargarEvaluaciones()
                onExito()
            } catch (e: Exception) {
                onError("Error al guardar localmente: ${e.localizedMessage}")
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

        val notaFinal = calificacion ?: 1.0

        viewModelScope.launch {
            try {
                val actualizadaLocal = evaluacion.copy(
                    nombreAlumno = nombreAlumno.trim(),
                    calificacion = notaFinal,
                    comentarios = comentarios.trim(),
                    sincronizado = false
                )
                dao.registrarEvaluacion(actualizadaLocal)

                try {
                    ApiClient.evaluacionService.actualizarEvaluacion(
                        id = evaluacion.id,
                        evaluacion = EvaluacionRequest(
                            nombreAlumno = nombreAlumno.trim(),
                            calificacion = notaFinal,
                            comentarios = comentarios.trim()
                        )
                    )
                    dao.marcarComoSincronizada(evaluacion.id)
                    modoOfflineActivo = false
                } catch (_: Exception) {
                    modoOfflineActivo = true
                }

                cargarEvaluaciones()
                onExito()
            } catch (e: Exception) {
                onError("Error al editar: ${e.localizedMessage}")
            }
        }
    }

    fun cargarEvaluaciones() {
        viewModelScope.launch {
            val locales = dao.obtenerTodasEvaluaciones()
            listaEvaluaciones = locales.distinctBy { it.id }

            try {
                val pendientes = dao.obtenerEvaluacionesPendientesSync()
                for (pendiente in pendientes) {
                    ApiClient.evaluacionService.crearEvaluacion(
                        EvaluacionRequest(
                            nombreAlumno = pendiente.nombreAlumno,
                            calificacion = pendiente.calificacion,
                            comentarios = pendiente.comentarios
                        )
                    )
                    dao.marcarComoSincronizada(pendiente.id)
                }

                val remotas = ApiClient.evaluacionService.obtenerEvaluaciones()
                if (remotas.isNotEmpty()) {
                    val localesActuales = dao.obtenerTodasEvaluaciones()
                    val localesPorId = localesActuales.associateBy { it.id }

                    val combinadas = remotas.map { rem ->
                        val local = localesPorId[rem.id]
                            ?: localesActuales.firstOrNull { loc ->
                                loc.nombreAlumno.trim().equals(rem.nombreAlumno.trim(), ignoreCase = true) &&
                                        loc.calificacion == rem.calificacion &&
                                        loc.comentarios.trim() == rem.comentarios.trim()
                            }

                        rem.aEntidadLocal().copy(
                            archivoNombre = local?.archivoNombre,
                            archivoRuta = local?.archivoRuta,
                            rubricaId = local?.rubricaId,
                            puntajeObtenido = local?.puntajeObtenido,
                            puntajeTotal = local?.puntajeTotal
                        )
                    }

                    val idsYaIncluidos = combinadas.map { it.id }.toSet()
                    val clavesRemotas = combinadas.map { claveEvaluacion(it) }.toSet()

                    val soloLocales = localesActuales.filter { loc ->
                        loc.id !in idsYaIncluidos && claveEvaluacion(loc) !in clavesRemotas
                    }

                    listaEvaluaciones = (soloLocales + combinadas).distinctBy { it.id }
                }
                modoOfflineActivo = false
            } catch (_: Exception) {
                modoOfflineActivo = true
                listaEvaluaciones = dao.obtenerTodasEvaluaciones().distinctBy { it.id }
            }
        }
    }

    private fun claveEvaluacion(eval: Evaluacion): String {
        return "${eval.nombreAlumno.trim().lowercase()}_${eval.calificacion}_${eval.comentarios.trim()}"
    }

    fun eliminarEvaluacion(evaluacion: Evaluacion) {
        viewModelScope.launch {
            try {
                evaluacion.archivoRuta?.let { ruta ->
                    withContext(Dispatchers.IO) { File(ruta).delete() }
                }
                dao.eliminarEvaluacion(evaluacion)
                dao.eliminarEvaluacionPorContenido(
                    nombreAlumno = evaluacion.nombreAlumno,
                    calificacion = evaluacion.calificacion,
                    comentarios = evaluacion.comentarios
                )

                try {
                    if (evaluacion.id > 0) {
                        ApiClient.evaluacionService.eliminarEvaluacion(evaluacion.id)
                    }
                    modoOfflineActivo = false
                } catch (_: Exception) {
                    modoOfflineActivo = true
                }

                cargarEvaluaciones()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}