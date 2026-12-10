package com.example.alertatempranagalpones.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatempranagalpones.data.local.AlmacenSesionPrefs
import com.example.alertatempranagalpones.data.remote.RetrofitClient
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import com.example.alertatempranagalpones.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val email: String = "",
    val rol: String = "",
    val nombre: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val errorNombre: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null,
    val claveVisible: Boolean = false,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val guardado: Boolean = false
)

class PerfilViewModel(
    application: Application,
    private val repositorio: AuthRepository
) : AndroidViewModel(application) {

    // Constructor que usa la app: arma el repositorio real
    constructor(application: Application) : this(
        application,
        AuthRepository(RetrofitClient.authApi, AlmacenSesionPrefs(application))
    )

    // El perfil parte con los datos del usuario que inició sesión
    private val _uiState = MutableStateFlow(estadoInicial())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private fun estadoInicial(): PerfilUiState {
        val usuario = repositorio.usuarioActual() ?: return PerfilUiState()
        return PerfilUiState(email = usuario.email, rol = usuario.rol, nombre = usuario.nombre)
    }

    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(
                nombre = valor,
                errorNombre = Validaciones.nombre(valor),
                errorGeneral = null,
                guardado = false
            )
        }
    }

    // La contraseña nueva es opcional: vacía significa "no cambiarla"
    fun onClaveChange(valor: String) {
        _uiState.update {
            it.copy(
                clave = valor,
                errorClave = if (valor.isEmpty()) null else Validaciones.clave(valor),
                errorConfirmar = if (it.confirmar.isEmpty()) null
                else Validaciones.confirmacion(valor, it.confirmar),
                errorGeneral = null,
                guardado = false
            )
        }
    }

    fun onConfirmarChange(valor: String) {
        _uiState.update {
            it.copy(
                confirmar = valor,
                errorConfirmar = if (valor.isEmpty()) null
                else Validaciones.confirmacion(it.clave, valor),
                errorGeneral = null,
                guardado = false
            )
        }
    }

    fun alternarVisibilidadClave() {
        _uiState.update { it.copy(claveVisible = !it.claveVisible) }
    }

    fun validarFormulario(): Boolean {
        val actual = _uiState.value
        val cambiaClave = actual.clave.isNotEmpty() || actual.confirmar.isNotEmpty()
        val errorNombre = Validaciones.nombre(actual.nombre)
        val errorClave = if (cambiaClave) Validaciones.clave(actual.clave) else null
        val errorConfirmar =
            if (cambiaClave) Validaciones.confirmacion(actual.clave, actual.confirmar) else null
        _uiState.update {
            it.copy(
                errorNombre = errorNombre,
                errorClave = errorClave,
                errorConfirmar = errorConfirmar
            )
        }
        return errorNombre == null && errorClave == null && errorConfirmar == null
    }

    /** Valida el formulario y, si está bien, guarda los cambios en el servidor. */
    fun guardar() {
        if (!validarFormulario()) return
        val actual = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, guardado = false) }
            val nuevaClave = if (actual.clave.isEmpty()) null else actual.clave
            when (val resultado = repositorio.actualizarPerfil(actual.nombre, nuevaClave)) {
                is ResultadoAuth.Exito -> _uiState.update {
                    it.copy(
                        cargando = false,
                        guardado = true,
                        nombre = resultado.usuario.nombre,
                        clave = "",
                        confirmar = "",
                        errorClave = null,
                        errorConfirmar = null
                    )
                }
                is ResultadoAuth.Error -> _uiState.update {
                    it.copy(cargando = false, errorGeneral = resultado.mensaje)
                }
            }
        }
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
    }
}
