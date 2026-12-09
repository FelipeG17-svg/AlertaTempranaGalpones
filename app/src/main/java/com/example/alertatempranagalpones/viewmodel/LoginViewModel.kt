package com.example.alertatempranagalpones.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatempranagalpones.data.local.AlmacenSesionPrefs
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.RetrofitClient
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val claveVisible: Boolean = false,
    val cargando: Boolean = false,
    val errorGeneral: String? = null
)

class LoginViewModel(
    application: Application,
    private val repositorio: AuthRepository
) : AndroidViewModel(application) {

    // Constructor que usa la app: arma el repositorio real
    constructor(application: Application) : this(
        application,
        AuthRepository(RetrofitClient.authApi, AlmacenSesionPrefs(application))
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreoChange(valor: String) {
        _uiState.update {
            // Valida mientras escribe, pero no molesta con un error si el campo está vacío
            it.copy(
                correo = valor,
                errorCorreo = if (valor.isBlank()) null else validarCorreo(valor),
                errorGeneral = null
            )
        }
    }

    fun onClaveChange(valor: String) {
        _uiState.update {
            it.copy(
                clave = valor,
                errorClave = if (valor.isBlank()) null else validarClave(valor),
                errorGeneral = null
            )
        }
    }

    fun alternarVisibilidadClave() {
        _uiState.update { it.copy(claveVisible = !it.claveVisible) }
    }

    fun validarFormulario(): Boolean {
        val actual = _uiState.value
        val errorCorreo = validarCorreo(actual.correo)
        val errorClave = validarClave(actual.clave)
        _uiState.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
        return errorCorreo == null && errorClave == null
    }

    /** Valida el formulario y, si está bien, consulta al servidor. Llama a alExito con el usuario. */
    fun iniciarSesion(alExito: (Usuario) -> Unit) {
        if (!validarFormulario()) return
        val actual = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            when (val resultado = repositorio.iniciarSesion(actual.correo, actual.clave)) {
                is ResultadoAuth.Exito -> {
                    _uiState.update { it.copy(cargando = false) }
                    alExito(resultado.usuario)
                }
                is ResultadoAuth.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    private fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !patronCorreo.matches(correo.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    private fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "La contraseña es obligatoria"
        clave.length < 6 -> "Debe tener al menos 6 caracteres"
        else -> null
    }
}
