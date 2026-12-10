package com.example.alertatempranagalpones.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertatempranagalpones.data.model.Rol
import com.example.alertatempranagalpones.ui.components.CampoFormulario
import com.example.alertatempranagalpones.viewmodel.PerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }

    // El rol se convierte en objeto: cada subclase responde distinto (polimorfismo)
    val rol = Rol.desdeNombre(estado.rol)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(estado.email, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Rol: ${rol.etiqueta}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Puede editar galpones: ${siNo(rol.puedeEditarGalpones())}")
                    Text("Puede gestionar usuarios: ${siNo(rol.puedeGestionarUsuarios())}")
                    Text("Puede registrar acciones: ${siNo(rol.puedeRegistrarAcciones())}")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Modificar datos", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            CampoFormulario(
                valor = estado.nombre,
                alCambiar = viewModel::onNombreChange,
                etiqueta = "Nombre completo",
                icono = Icons.Default.Person,
                error = estado.errorNombre
            )
            Spacer(modifier = Modifier.height(8.dp))

            CampoFormulario(
                valor = estado.clave,
                alCambiar = viewModel::onClaveChange,
                etiqueta = "Nueva contraseña (opcional)",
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
                etiqueta = "Repite la nueva contraseña",
                icono = Icons.Default.Lock,
                error = estado.errorConfirmar,
                esClave = true,
                claveVisible = estado.claveVisible,
                alAlternarClave = viewModel::alternarVisibilidadClave,
                accionIme = ImeAction.Done,
                alAceptar = viewModel::guardar
            )

            AnimatedVisibility(visible = estado.errorGeneral != null) {
                Text(
                    text = estado.errorGeneral ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            AnimatedVisibility(visible = estado.guardado) {
                Text(
                    text = "Perfil actualizado correctamente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = viewModel::guardar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar cambios")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { confirmarSalida = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Quieres salir de tu cuenta?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    viewModel.cerrarSesion()
                    onCerrarSesion()
                }) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") }
            }
        )
    }
}

private fun siNo(valor: Boolean) = if (valor) "Sí" else "No"
