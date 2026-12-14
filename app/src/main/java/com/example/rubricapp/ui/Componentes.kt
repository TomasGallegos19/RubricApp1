package com.example.rubricapp.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.rubricapp.data.Evaluacion
import com.example.rubricapp.data.FeriadoDto
import java.io.File
import java.net.URLConnection
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val NOTA_APROBACION = 4.0

private fun formatearNota(nota: Double): String =
    String.format(Locale.forLanguageTag("es-CL"), "%.1f", nota)

private fun formatearPuntajeCorto(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toInt().toString()
    else String.format(Locale.forLanguageTag("es-CL"), "%.1f", valor)

private fun formatearFecha(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-CL")))
} catch (e: Exception) {
    iso
}

@Composable
fun EncabezadoInstitucional(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(listOf(VerdeInstitucional, VerdeOscuro)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 16.dp)
    ) {
        if (onVolver != null) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            if (subtitulo != null) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(3.dp)
                    .background(Dorado, RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
fun PantallaBase(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EncabezadoInstitucional(titulo, subtitulo, onVolver)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
fun TarjetaFormulario(contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    teclado: KeyboardType = KeyboardType.Text,
    unaLinea: Boolean = true,
    minLineas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = if (icono != null) {
            { Icon(icono, contentDescription = null) }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        singleLine = unaLinea,
        minLines = minLineas,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CampoContrasena(
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    etiqueta: String = "Contraseña"
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña"
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun SelectorOpciones(
    opciones: List<String>,
    seleccionada: String,
    onSeleccion: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VerdeClaro, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        opciones.forEach { opcion ->
            val activa = opcion == seleccionada
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (activa) VerdeInstitucional else Color.Transparent)
                    .clickable { onSeleccion(opcion) }
            ) {
                Text(
                    text = opcion,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (activa) Color.White else VerdeInstitucional
                )
            }
        }
    }
}

@Composable
fun MensajeError(texto: String) {
    if (texto.isNotEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NotaReprobada.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = NotaReprobada
            )
        }
    }
}

@Composable
fun BotonPrimario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = VerdeInstitucional),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdeInstitucional),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun BotonPeligro(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = NotaReprobada),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun OpcionMenu(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(VerdeClaro, RoundedCornerShape(12.dp))
            ) {
                Icon(icono, contentDescription = null, tint = VerdeInstitucional)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TarjetaFeriados(estado: String?, feriados: List<FeriadoDto>) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = VerdeClaro),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DateRange, contentDescription = null, tint = VerdeInstitucional)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Próximos feriados",
                    style = MaterialTheme.typography.titleMedium,
                    color = VerdeInstitucional
                )
            }
            Spacer(Modifier.height(8.dp))
            when {
                estado != null -> Text(
                    text = estado,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                feriados.isEmpty() -> Text(
                    text = "Sin feriados disponibles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> feriados.forEach { feriado ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatearFecha(feriado.fecha),
                            style = MaterialTheme.typography.labelLarge,
                            color = VerdeInstitucional,
                            modifier = Modifier.width(72.dp)
                        )
                        Text(
                            text = feriado.nombre,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InsigniaNota(nota: Double) {
    val color = if (nota >= NOTA_APROBACION) NotaAprobada else NotaReprobada
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = formatearNota(nota),
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Text(
            text = if (nota >= NOTA_APROBACION) "Aprobado" else "Reprobado",
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Composable
fun Avatar(nombre: String, tamano: Dp = 44.dp) {
    val iniciales = nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .background(VerdeClaro, CircleShape)
    ) {
        Text(
            text = iniciales,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = (tamano.value * 0.38f).sp),
            color = VerdeInstitucional
        )
    }
}

@Composable
fun TarjetaEvaluacion(
    evaluacion: Evaluacion,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onVerDetalles: (() -> Unit)? = null
) {
    val aprobado = evaluacion.calificacion >= NOTA_APROBACION
    val context = LocalContext.current

    Card(
        onClick = { onVerDetalles?.invoke() },
        enabled = onVerDetalles != null,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            disabledContainerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(if (aprobado) NotaAprobada else NotaReprobada)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Avatar(evaluacion.nombreAlumno)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = evaluacion.nombreAlumno,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (evaluacion.puntajeObtenido != null && evaluacion.puntajeTotal != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VerdeClaro,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Puntaje: ${formatearPuntajeCorto(evaluacion.puntajeObtenido)} / ${formatearPuntajeCorto(evaluacion.puntajeTotal)} pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VerdeInstitucional,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (evaluacion.comentarios.isNotBlank())
                                evaluacion.comentarios else "Sin comentarios",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InsigniaNota(evaluacion.calificacion)
                }

                if (!evaluacion.archivoNombre.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VerdeClaro,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val ruta = evaluacion.archivoRuta
                                if (!ruta.isNullOrBlank()) {
                                    abrirAdjunto(context, ruta)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Archivo no disponible en este dispositivo",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AttachFile,
                                contentDescription = null,
                                tint = VerdeInstitucional,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = evaluacion.archivoNombre,
                                style = MaterialTheme.typography.bodySmall,
                                color = VerdeInstitucional,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (onVerDetalles != null) {
                        TextButton(onClick = onVerDetalles) {
                            Icon(
                                Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = VerdeInstitucional,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Ver detalles",
                                color = VerdeInstitucional,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    IconButton(onClick = onEditar) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Editar evaluación",
                            tint = VerdeInstitucional
                        )
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Eliminar evaluación",
                            tint = NotaReprobada
                        )
                    }
                }
            }
        }
    }
}

private fun abrirAdjunto(context: Context, ruta: String) {
    val archivo = File(ruta)
    if (!archivo.exists()) {
        Toast.makeText(context, "El archivo ya no existe en el dispositivo", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
        val mime = URLConnection.guessContentTypeFromName(archivo.name) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No hay una app para abrir este archivo", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ResumenEvaluaciones(total: Int, promedio: Double, aprobados: Int) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = VerdeClaro),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Dato("Total", total.toString())
            Dato("Promedio", formatearNota(promedio))
            Dato("Aprobados", "$aprobados/$total")
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor,
            style = MaterialTheme.typography.headlineMedium,
            color = VerdeInstitucional
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EstadoVacio(mensaje: String, detalle: String? = null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(VerdeClaro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Dorado, CircleShape)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(text = mensaje, style = MaterialTheme.typography.titleMedium)
            if (detalle != null) {
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}