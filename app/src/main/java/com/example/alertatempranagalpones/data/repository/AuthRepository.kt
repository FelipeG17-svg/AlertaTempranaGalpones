package com.example.alertatempranagalpones.data.repository

import com.example.alertatempranagalpones.data.local.AlmacenSesion
import com.example.alertatempranagalpones.data.model.LoginRequest
import com.example.alertatempranagalpones.data.model.MensajeError
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.AuthApi
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Resultado de una operación de autenticación: o salió bien, o hay un mensaje de error. */
sealed class ResultadoAuth {
    data class Exito(val usuario: Usuario) : ResultadoAuth()
    data class Error(val mensaje: String) : ResultadoAuth()
}

class AuthRepository(
    private val api: AuthApi,
    private val sesion: AlmacenSesion
) {

    suspend fun iniciarSesion(correo: String, clave: String): ResultadoAuth {
        return try {
            val respuesta = api.login(LoginRequest(correo.trim().lowercase(), clave))
            val usuario = respuesta.body()
            if (respuesta.isSuccessful && usuario != null) {
                sesion.guardar(usuario)
                ResultadoAuth.Exito(usuario)
            } else {
                ResultadoAuth.Error(mensajeDeError(respuesta, "Correo o contraseña incorrectos"))
            }
        } catch (e: IOException) {
            ResultadoAuth.Error(
                "No se pudo conectar con el servidor. Revisa que el backend esté encendido."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoAuth.Error("Ocurrió un error inesperado. Inténtalo de nuevo.")
        }
    }

    fun usuarioActual(): Usuario? = sesion.obtener()

    fun cerrarSesion() = sesion.cerrar()

    // Lee el campo "mensaje" que manda el backend cuando algo sale mal
    private fun mensajeDeError(respuesta: Response<*>, porDefecto: String): String {
        return try {
            val texto = respuesta.errorBody()?.string()
            Gson().fromJson(texto, MensajeError::class.java)?.mensaje ?: porDefecto
        } catch (e: Exception) {
            porDefecto
        }
    }
}
