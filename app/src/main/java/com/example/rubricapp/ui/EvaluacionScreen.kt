package com.example.rubricapp.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.rubricapp.logic.ValidadorEvaluacion

@Composable
fun EvaluacionScreen(
    viewModel: AuthViewModel,
    onGuardadoExitoso: () -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    var nombreAlumno by remember { mutableStateOf("") }
    var calificacion by remember { mutableStateOf("") }
    var aspectosAMejorar by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    var archivoUri by remember { mutableStateOf<Uri?>(null) }
    var archivoNombre by remember { mutableStateOf<String?>(null) }

    val selectorArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        archivoUri = uri
        archivoNombre = uri?.let { obtenerNombreArchivo(context, it) }
    }

    val validador = remember { ValidadorEvaluacion() }
    val notaPrevia = validador.parsearCalificacion(calificacion)
        ?.takeIf { validador.esCalificacionValida(it) }

    PantallaBase(
        titulo = "Nueva evaluación",
        subtitulo = "Escala de 1,0 a 7,0",
        onVolver = onVolver
    ) {
        TarjetaFormulario {
            CampoTexto(
                valor = nombreAlumno,
                onCambio = { nombreAlumno = it },
                etiqueta = "Nombre del alumno",
                icono = Icons.Filled.Person
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoTexto(
                    valor = calificacion,
                    onCambio = { calificacion = it },
                    etiqueta = "Calificación (ej: 5,5)",
                    modifier = Modifier.weight(1f),
                    icono = Icons.Filled.Star,
                    teclado = KeyboardType.Decimal
                )
                if (notaPrevia != null) {
                    InsigniaNota(notaPrevia)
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
                texto = "Guardar y volver",
                onClick = {
                    if (nombreAlumno.isNotBlank() && calificacion.isNotBlank()) {
                        viewModel.guardarEvaluacion(
                            nombreAlumno = nombreAlumno,
                            calificacionStr = calificacion,
                            comentarios = aspectosAMejorar,
                            context = context,
                            archivoUri = archivoUri,
                            onExito = { onGuardadoExitoso() },
                            onError = { mensajeError = it }
                        )
                    } else {
                        mensajeError = "Complete el nombre y la calificación."
                    }
                }
            )
        }
    }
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