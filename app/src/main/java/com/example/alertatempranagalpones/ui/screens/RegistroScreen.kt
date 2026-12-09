package com.example.alertatempranagalpones.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertatempranagalpones.ui.components.CampoFormulario
import com.example.alertatempranagalpones.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("Volver")
        }

        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Las cuentas nuevas parten con el rol Operario",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        CampoFormulario(
            valor = estado.nombre,
            alCambiar = viewModel::onNombreChange,
            etiqueta = "Nombre completo",
            icono = Icons.Default.Person,
            error = estado.errorNombre
        )
        Spacer(modifier = Modifier.height(8.dp))

        CampoFormulario(
            valor = estado.correo,
            alCambiar = viewModel::onCorreoChange,
            etiqueta = "Correo electrónico",
            icono = Icons.Default.Email,
            error = estado.errorCorreo,
            tipoTeclado = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(8.dp))

        CampoFormulario(
            valor = estado.clave,
            alCambiar = viewModel::onClaveChange,
            etiqueta = "Contraseña",
            icono = Icons.Default.Lock,
            error = estado.errorClave,
            esClave = true,
            claveVisible = estado.claveVisible,
            alAlternarClave = viewModel::alternarVisibilidadClave
        )
        Spacer(modifier = Modifier.height(8.dp))

        CampoFormulario(
            valor = estado.confirmar,
            alCambiar = viewModel::onConfirmarChange,
            etiqueta = "Repite la contraseña",
            icono = Icons.Default.Lock,
            error = estado.errorConfirmar,
            esClave = true,
            claveVisible = estado.claveVisible,
            alAlternarClave = viewModel::alternarVisibilidadClave,
            accionIme = ImeAction.Done,
            alAceptar = viewModel::registrar
        )

        // El error del servidor (por ejemplo "correo ya registrado") aparece con animación
        AnimatedVisibility(visible = estado.errorGeneral != null) {
            Text(
                text = estado.errorGeneral ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = viewModel::registrar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Crear cuenta")
            }
        }
    }

    if (estado.registrado) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Cuenta creada") },
            text = { Text("Ya puedes iniciar sesión con tu correo y tu contraseña.") },
            confirmButton = {
                TextButton(onClick = onVolver) {
                    Text("Ir a iniciar sesión")
                }
            }
        )
    }
}
