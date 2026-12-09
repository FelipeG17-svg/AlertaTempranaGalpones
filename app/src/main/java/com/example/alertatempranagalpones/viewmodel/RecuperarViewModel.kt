package com.example.alertatempranagalpones.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatempranagalpones.data.local.AlmacenSesionPrefs
import com.example.alertatempranagalpones.data.remote.RetrofitClient
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoRecuperacion
import com.example.alertatempranagalpones.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val correo: String = "",
    val errorCorreo: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val contrasenaTemporal: String? = null
)

class RecuperarViewModel(
    application: Application,
    private val repositorio: AuthRepository
) : AndroidViewModel(application) {

    // Constructor que usa la app: arma el repositorio real
    constructor(application: Application) : this(
        application,
        AuthRepository(RetrofitClient.authApi, AlmacenSesionPrefs(application))
    )

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun onCorreoChange(valor: String) {
        _uiState.update {
            it.copy(
                correo = valor,
                errorCorreo = if (valor.isBlank()) null else Validaciones.correo(valor),
                errorGeneral = null,
                contrasenaTemporal = null
            )
        }
    }

    fun validarFormulario(): Boolean {
        val error = Validaciones.correo(_uiState.value.correo)
        _uiState.update { it.copy(errorCorreo = error) }
        return error == null
    }

    /** Valida el correo y pide al servidor una contraseña temporal. */
    fun recuperar() {
        if (!validarFormulario()) return
        val correo = _uiState.value.correo
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, contrasenaTemporal = null) }
            when (val resultado = repositorio.recuperarClave(correo)) {
                is ResultadoRecuperacion.Exito -> {
                    _uiState.update {
                        it.copy(cargando = false, contrasenaTemporal = resultado.contrasenaTemporal)
                    }
                }
                is ResultadoRecuperacion.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }
}
