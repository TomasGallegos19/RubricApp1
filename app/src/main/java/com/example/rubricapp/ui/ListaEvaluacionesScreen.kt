package com.example.rubricapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.logic.ValidadorEvaluacion
import java.util.Locale

@Composable
fun ListaEvaluacionesScreen(
    viewModel: AuthViewModel,
    onVolver: () -> Unit
) {
    var evaluacionDetalle by remember { mutableStateOf<Evaluacion?>(null) }
    var evaluacionAEditar by remember { mutableStateOf<Evaluacion?>(null) }
    var evaluacionAEliminar by remember { mutableStateOf<Evaluacion?>(null) }
    var nombreEdit by remember { mutableStateOf("") }
    var notaEdit by remember { mutableStateOf("") }
    var comentariosEdit by remember { mutableStateOf("") }
    var mensajeErrorEdit by remember { mutableStateOf<String?>(null) }

    val validador = remember { ValidadorEvaluacion() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) { viewModel.cargarEvaluaciones() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.cargarEvaluaciones()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val lista = viewModel.listaEvaluaciones
    val pendientesCount = lista.count { !it.sincronizado }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EncabezadoInstitucional(
            titulo = "Evaluaciones",
            subtitulo = if (lista.size == 1) "1 evaluación registrada"
            else "${lista.size} evaluaciones registradas",
            onVolver = onVolver
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (pendientesCount == 0) {
                    "Todo sincronizado"
                } else {
                    "$pendientesCount pendiente(s) por subir"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { viewModel.cargarEvaluaciones() }) {
                Text("Sincronizar", fontWeight = FontWeight.SemiBold)
            }
        }

        if (lista.isEmpty()) {
            EstadoVacio(
                mensaje = "Aún no hay evaluaciones",
                detalle = "Las que registres aparecerán aquí."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val notas = lista.map { it.calificacion }
                    ResumenEvaluaciones(
                        total = lista.size,
                        promedio = validador.calcularPromedio(notas),
                        aprobados = notas.count { validador.estaAprobado(it) }
                    )
                }
                items(lista, key = { it.id }) { evaluacion ->
                    TarjetaEvaluacion(
                        evaluacion = evaluacion,
                        onVerDetalles = { evaluacionDetalle = evaluacion },
                        onEditar = {
                            evaluacionAEditar = evaluacion
                            nombreEdit = evaluacion.nombreAlumno
                            notaEdit = evaluacion.calificacion.toString()
                            comentariosEdit = evaluacion.comentarios
                            mensajeErrorEdit = null
                        },
                        onEliminar = { evaluacionAEliminar = evaluacion }
                    )
                }
            }
        }
    }

    evaluacionDetalle?.let { actual ->
        AlertDialog(
            onDismissRequest = { evaluacionDetalle = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = actual.nombreAlumno,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    InsigniaNota(actual.calificacion)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (actual.sincronizado) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = if (actual.sincronizado) "Sincronizado en la nube" else "Guardado localmente (Offline)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    if (actual.puntajeObtenido != null && actual.puntajeTotal != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Resultado según rúbrica",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${formatearPts(actual.puntajeObtenido)} / ${formatearPts(actual.puntajeTotal)} puntos obtenidos",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Detalle y puntos marcados",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = actual.comentarios.ifBlank { "Sin comentarios ni desglose registrado." },
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (!actual.archivoNombre.isNullOrBlank()) {
                        HorizontalDivider()
                        Text(
                            text = "Archivo adjunto: ${actual.archivoNombre}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { evaluacionDetalle = null }) {
                    Text("Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    evaluacionAEditar?.let { actual ->
        AlertDialog(
            onDismissRequest = { evaluacionAEditar = null },
            title = { Text("Editar evaluación") },
            text = {
                Column(verticalArrangement = spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombreEdit,
                        onValueChange = { nombreEdit = it },
                        label = { Text("Nombre del alumno") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notaEdit,
                        onValueChange = { notaEdit = it },
                        label = { Text("Calificación (1,0 - 7,0)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = comentariosEdit,
                        onValueChange = { comentariosEdit = it },
                        label = { Text("Detalle / Comentarios") },
                        minLines = 3
                    )
                    mensajeErrorEdit?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.editarEvaluacion(
                        evaluacion = actual,
                        nombreAlumno = nombreEdit,
                        calificacionStr = notaEdit,
                        comentarios = comentariosEdit,
                        onExito = { evaluacionAEditar = null },
                        onError = { mensajeErrorEdit = it }
                    )
                }) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEditar = null }) { Text("Cancelar") }
            }
        )
    }

    evaluacionAEliminar?.let { actual ->
        AlertDialog(
            onDismissRequest = { evaluacionAEliminar = null },
            title = { Text("Eliminar evaluación") },
            text = { Text("¿Eliminar la evaluación de ${actual.nombreAlumno}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarEvaluacion(actual)
                    evaluacionAEliminar = null
                }) {
                    Text("Eliminar", color = NotaReprobada, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

private fun formatearPts(valor: Double): String {
    return if (valor % 1.0 == 0.0) valor.toInt().toString() else String.format(Locale.US, "%.1f", valor)
}