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

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null,
    val claveVisible: Boolean = false,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val registrado: Boolean = false
)

class RegistroViewModel(
    application: Application,
    private val repositorio: AuthRepository
) : AndroidViewModel(application) {

    // Constructor que usa la app: arma el repositorio real
    constructor(application: Application) : this(
        application,
        AuthRepository(RetrofitClient.authApi, AlmacenSesionPrefs(application))
    )

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    // Cada campo se valida mientras se escribe, pero sin molestar si está vacío
    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(
                nombre = valor,
                errorNombre = if (valor.isBlank()) null else Validaciones.nombre(valor),
                errorGeneral = null
            )
        }
    }

    fun onCorreoChange(valor: String) {
        _uiState.update {
            it.copy(
                correo = valor,
                errorCorreo = if (valor.isBlank()) null else Validaciones.correo(valor),
                errorGeneral = null
            )
        }
    }

    fun onClaveChange(valor: String) {
        _uiState.update {
            it.copy(
                clave = valor,
                errorClave = if (valor.isBlank()) null else Validaciones.clave(valor),
                // Si ya escribió la confirmación, se vuelve a comparar con la clave nueva
                errorConfirmar = if (it.confirmar.isBlank()) null
                else Validaciones.confirmacion(valor, it.confirmar),
                errorGeneral = null
            )
        }
    }

    fun onConfirmarChange(valor: String) {
        _uiState.update {
            it.copy(
                confirmar = valor,
                errorConfirmar = if (valor.isBlank()) null
                else Validaciones.confirmacion(it.clave, valor),
                errorGeneral = null
            )
        }
    }

    fun alternarVisibilidadClave() {
        _uiState.update { it.copy(claveVisible = !it.claveVisible) }
    }

    fun validarFormulario(): Boolean {
        val actual = _uiState.value
        val errorNombre = Validaciones.nombre(actual.nombre)
        val errorCorreo = Validaciones.correo(actual.correo)
        val errorClave = Validaciones.clave(actual.clave)
        val errorConfirmar = Validaciones.confirmacion(actual.clave, actual.confirmar)
        _uiState.update {
            it.copy(
                errorNombre = errorNombre,
                errorCorreo = errorCorreo,
                errorClave = errorClave,
                errorConfirmar = errorConfirmar
            )
        }
        return errorNombre == null && errorCorreo == null &&
            errorClave == null && errorConfirmar == null
    }

    /** Valida el formulario y, si está bien, crea la cuenta en el servidor. */
    fun registrar() {
        if (!validarFormulario()) return
        val actual = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            when (val resultado = repositorio.registrar(actual.nombre, actual.correo, actual.clave)) {
                is ResultadoAuth.Exito -> {
                    _uiState.update { it.copy(cargando = false, registrado = true) }
                }
                is ResultadoAuth.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }
}
