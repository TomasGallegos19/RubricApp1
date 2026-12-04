package com.example.rubricapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rubricapp.R

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginExitoso: () -> Unit,
    onNavegarRegistro: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VerdeInstitucional, VerdeOscuro)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 32.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(104.dp)
                    .background(Color.White, CircleShape)
                    .border(3.dp, Dorado, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Logo institucional",
                    modifier = Modifier.size(80.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "RubricApp",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Sistema de evaluación académica",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.background,
                    RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ingresa con tu cuenta institucional",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            CampoTexto(
                valor = correo,
                onCambio = { correo = it },
                etiqueta = "Correo electrónico",
                icono = Icons.Filled.Email,
                teclado = KeyboardType.Email
            )

            Spacer(Modifier.height(12.dp))

            CampoContrasena(
                valor = contrasena,
                onCambio = { contrasena = it }
            )

            if (mensajeError.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                MensajeError(mensajeError)
            }

            Spacer(Modifier.height(24.dp))

            BotonPrimario(
                texto = "Iniciar sesión",
                onClick = {
                    viewModel.iniciarSesion(
                        correo = correo,
                        contrasena = contrasena,
                        onExito = { onLoginExitoso() },
                        onError = { mensajeError = "Credenciales incorrectas" }
                    )
                }
            )

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onNavegarRegistro,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "¿No tienes cuenta? Regístrate aquí",
                    color = VerdeInstitucional,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "“La excelencia educativa se construye con rigor y vocación.”",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
