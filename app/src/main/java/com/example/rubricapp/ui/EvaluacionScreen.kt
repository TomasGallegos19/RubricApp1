package com.example.rubricapp.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rubricapp.data.RubricaCompleta
import com.example.rubricapp.logic.ValidadorEvaluacion
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EvaluacionScreen(
    viewModel: AuthViewModel,
    onGuardadoExitoso: () -> Unit,
    onVolver: () -> Unit,
    onIrACrearRubrica: () -> Unit = {}
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarRubricas()
    }

    var modoEvaluacion by remember { mutableIntStateOf(0) }

    var nombreAlumno by remember { mutableStateOf("") }
    var calificacionManual by remember { mutableStateOf("") }
    var aspectosAMejorar by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }

    val rubricasDisponibles = viewModel.listaRubricas
    var menuRubricasExpandido by remember { mutableStateOf(false) }
    var rubricaSeleccionada by remember(rubricasDisponibles) {
        mutableStateOf<RubricaCompleta?>(rubricasDisponibles.firstOrNull())
    }

    val puntajesPorCriterio = remember { mutableStateMapOf<Int, Double>() }

    LaunchedEffect(rubricaSeleccionada?.rubrica?.id) {
        puntajesPorCriterio.clear()
    }

    var archivoUri by remember { mutableStateOf<Uri?>(null) }
    var archivoNombre by remember { mutableStateOf<String?>(null) }

    val selectorArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        archivoUri = uri
        archivoNombre = uri?.let { obtenerNombreArchivo(context, it) }
    }

    val validador = remember { ValidadorEvaluacion() }

    val nivelesOrdenados = remember(rubricaSeleccionada) {
        rubricaSeleccionada?.niveles?.sortedByDescending { it.puntos } ?: emptyList()
    }
    val puntajeMaxPorCriterio = nivelesOrdenados.firstOrNull()?.puntos ?: 0.0
    val cantidadCriterios = rubricaSeleccionada?.criterios?.size ?: 0
    val puntajeTotalRubrica = puntajeMaxPorCriterio * cantidadCriterios
    val puntajeObtenidoRubrica = puntajesPorCriterio.values.sum()

    val notaCalculadaRubrica = remember(
        puntajeObtenidoRubrica,
        puntajeTotalRubrica,
        rubricaSeleccionada?.rubrica?.exigencia
    ) {
        if (rubricaSeleccionada != null && puntajeTotalRubrica > 0.0) {
            viewModel.calcularNotaPreviewRubrica(
                puntajeObtenido = puntajeObtenidoRubrica,
                puntajeTotal = puntajeTotalRubrica,
                exigencia = rubricaSeleccionada?.rubrica?.exigencia ?: 0.60
            )
        } else null
    }

    val notaPreviaManual = validador.parsearCalificacion(calificacionManual)
        ?.takeIf { validador.esCalificacionValida(it) }

    PantallaBase(
        titulo = "Nueva evaluación",
        subtitulo = "Modo offline activo • Escala 1,0 a 7,0",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            CampoTexto(
                valor = nombreAlumno,
                onCambio = { nombreAlumno = it },
                etiqueta = "Nombre del alumno",
                icono = Icons.Filled.Person
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modoEvaluacion == 0,
                    onClick = {
                        modoEvaluacion = 0
                        mensajeError = ""
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Con rúbrica")
                }
                SegmentedButton(
                    selected = modoEvaluacion == 1,
                    onClick = {
                        modoEvaluacion = 1
                        mensajeError = ""
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Nota directa")
                }
            }

            if (modoEvaluacion == 0) {
                if (rubricasDisponibles.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Aún no tienes rúbricas creadas.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Crea una rúbrica con tus criterios y niveles (ej: Excelente 5 pts, Logrado 4 pts, Bien 3 pts) para calcular la nota automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            TextButton(onClick = onIrACrearRubrica) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Crear mi primera rúbrica")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = menuRubricasExpandido,
                            onExpandedChange = { menuRubricasExpandido = !menuRubricasExpandido },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = rubricaSeleccionada?.rubrica?.titulo ?: "Seleccionar rúbrica",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Rúbrica a aplicar") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuRubricasExpandido)
                                },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = menuRubricasExpandido,
                                onDismissRequest = { menuRubricasExpandido = false }
                            ) {
                                rubricasDisponibles.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${item.rubrica.titulo} (Exig. ${(item.rubrica.exigencia * 100).toInt()}%)"
                                            )
                                        },
                                        onClick = {
                                            rubricaSeleccionada = item
                                            menuRubricasExpandido = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(onClick = onIrACrearRubrica) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Nueva rúbrica",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    rubricaSeleccionada?.let { rubricaActual ->
                        rubricaActual.criterios.forEachIndexed { index, criterio ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${index + 1}. ${criterio.nombre}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        nivelesOrdenados.forEach { nivel ->
                                            val seleccionado =
                                                puntajesPorCriterio[criterio.id] == nivel.puntos
                                            val ptsTexto = if (nivel.puntos % 1.0 == 0.0) {
                                                "${nivel.puntos.toInt()} pts"
                                            } else {
                                                "${nivel.puntos} pts"
                                            }

                                            FilterChip(
                                                selected = seleccionado,
                                                onClick = {
                                                    puntajesPorCriterio[criterio.id] = nivel.puntos
                                                },
                                                label = {
                                                    Text("${nivel.etiqueta} ($ptsTexto)")
                                                },
                                                leadingIcon = if (seleccionado) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Puntaje obtenido",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = "${formatearNumero(puntajeObtenidoRubrica)} / ${formatearNumero(puntajeTotalRubrica)} pts",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Criterios evaluados: ${puntajesPorCriterio.size} de $cantidadCriterios",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                if (notaCalculadaRubrica != null) {
                                    InsigniaNota(notaCalculadaRubrica)
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CampoTexto(
                        valor = calificacionManual,
                        onCambio = { calificacionManual = it },
                        etiqueta = "Calificación (ej: 5,5)",
                        modifier = Modifier.weight(1f),
                        icono = Icons.Filled.Star,
                        teclado = KeyboardType.Decimal
                    )
                    if (notaPreviaManual != null) {
                        InsigniaNota(notaPreviaManual)
                    }
                }
            }

            CampoTexto(
                valor = aspectosAMejorar,
                onCambio = { aspectosAMejorar = it },
                etiqueta = "Aspectos a mejorar / Comentarios",
                unaLinea = false,
                minLineas = 3
            )

            if (archivoNombre == null) {
                OutlinedButton(
                    onClick = {
                        selectorArchivo.launch(
                            arrayOf(
                                "application/pdf",
                                "image/*",
                                "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "application/vnd.ms-excel",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Añadir archivo (opcional)", fontWeight = FontWeight.Medium)
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = archivoNombre ?: "",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(
                            onClick = {
                                archivoUri = null
                                archivoNombre = null
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Quitar archivo",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            MensajeError(mensajeError)

            BotonPrimario(
                texto = if (guardando) "Guardando..." else "Guardar y volver",
                onClick = {
                    if (guardando) return@BotonPrimario

                    if (nombreAlumno.isBlank()) {
                        mensajeError = "Ingrese el nombre del alumno."
                        return@BotonPrimario
                    }

                    if (modoEvaluacion == 0) {
                        val rubrica = rubricaSeleccionada
                        if (rubrica == null) {
                            mensajeError = "Seleccione o cree una rúbrica primero."
                            return@BotonPrimario
                        }
                        if (puntajesPorCriterio.size < rubrica.criterios.size) {
                            mensajeError = "Evalúe todos los criterios de la rúbrica antes de guardar."
                            return@BotonPrimario
                        }

                        guardando = true
                        val notaFinal = notaCalculadaRubrica ?: 1.0
                        val resumenRubrica = buildString {
                            append("Rúbrica: ${rubrica.rubrica.titulo}\n")
                            append("Puntaje: ${formatearNumero(puntajeObtenidoRubrica)} / ${formatearNumero(puntajeTotalRubrica)} pts (Exig. ${(rubrica.rubrica.exigencia * 100).toInt()}%)\n")
                            append("Desglose por criterio:\n")
                            rubrica.criterios.forEach { criterio ->
                                val ptsMarcados = puntajesPorCriterio[criterio.id] ?: 0.0
                                val nivelMarcado = nivelesOrdenados.find { it.puntos == ptsMarcados }?.etiqueta ?: "Personalizado"
                                append("• ${criterio.nombre}: $nivelMarcado (${formatearNumero(ptsMarcados)} pts)\n")
                            }
                            if (aspectosAMejorar.isNotBlank()) {
                                append("\nObservaciones:\n${aspectosAMejorar.trim()}")
                            }
                        }.trim()

                        viewModel.guardarEvaluacion(
                            nombreAlumno = nombreAlumno,
                            calificacionStr = String.format(Locale.US, "%.1f", notaFinal),
                            comentarios = resumenRubrica,
                            rubricaId = rubrica.rubrica.id,
                            puntajeObtenido = puntajeObtenidoRubrica,
                            puntajeTotal = puntajeTotalRubrica,
                            context = context,
                            archivoUri = archivoUri,
                            onExito = { onGuardadoExitoso() },
                            onError = {
                                guardando = false
                                mensajeError = it
                            }
                        )
                    } else {
                        if (calificacionManual.isBlank()) {
                            mensajeError = "Complete la calificación."
                            return@BotonPrimario
                        }

                        guardando = true
                        viewModel.guardarEvaluacion(
                            nombreAlumno = nombreAlumno,
                            calificacionStr = calificacionManual,
                            comentarios = aspectosAMejorar,
                            context = context,
                            archivoUri = archivoUri,
                            onExito = { onGuardadoExitoso() },
                            onError = {
                                guardando = false
                                mensajeError = it
                            }
                        )
                    }
                }
            )
        }
    }
}

private fun formatearNumero(valor: Double): String {
    return if (valor % 1.0 == 0.0) valor.toInt().toString() else String.format(Locale.US, "%.1f", valor)
}

private fun obtenerNombreArchivo(context: Context, uri: Uri): String {
    var nombre = "archivo_adjunto"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && idx >= 0) {
            nombre = cursor.getString(idx)
        }
    }
    return nombre
}