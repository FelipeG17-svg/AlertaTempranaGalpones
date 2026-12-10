package com.example.alertatempranagalpones.data.repository

import com.example.alertatempranagalpones.data.local.AlmacenSesion
import com.example.alertatempranagalpones.data.model.LoginRequest
import com.example.alertatempranagalpones.data.model.MensajeError
import com.example.alertatempranagalpones.data.model.PerfilRequest
import com.example.alertatempranagalpones.data.model.RecuperarRequest
import com.example.alertatempranagalpones.data.model.RegistroRequest
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.AuthApi
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Resultado de iniciar sesión o registrarse: o salió bien, o hay un mensaje de error. */
sealed class ResultadoAuth {
    data class Exito(val usuario: Usuario) : ResultadoAuth()
    data class Error(val mensaje: String) : ResultadoAuth()
}

/** Resultado de pedir una contraseña temporal. */
sealed class ResultadoRecuperacion {
    data class Exito(val contrasenaTemporal: String) : ResultadoRecuperacion()
    data class Error(val mensaje: String) : ResultadoRecuperacion()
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoAuth.Error(mensajeDeFalla(e))
        }
    }

    /** Crea una cuenta nueva. No inicia sesión: después de registrarse se vuelve al login. */
    suspend fun registrar(nombre: String, correo: String, clave: String): ResultadoAuth {
        return try {
            val respuesta = api.registrar(
                RegistroRequest(nombre.trim(), correo.trim().lowercase(), clave)
            )
            val usuario = respuesta.body()
            if (respuesta.isSuccessful && usuario != null) {
                ResultadoAuth.Exito(usuario)
            } else {
                ResultadoAuth.Error(
                    mensajeDeError(respuesta, "No se pudo crear la cuenta. Revisa los datos.")
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoAuth.Error(mensajeDeFalla(e))
        }
    }

    /** Pide al servidor una contraseña temporal para el correo indicado. */
    suspend fun recuperarClave(correo: String): ResultadoRecuperacion {
        return try {
            val respuesta = api.recuperar(RecuperarRequest(correo.trim().lowercase()))
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) {
                ResultadoRecuperacion.Exito(cuerpo.contrasenaTemporal)
            } else {
                ResultadoRecuperacion.Error(
                    mensajeDeError(respuesta, "No existe una cuenta con ese correo")
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoRecuperacion.Error(mensajeDeFalla(e))
        }
    }

    /**
     * Modifica el nombre del usuario con la sesión iniciada y, si se entrega, su contraseña.
     * Con nuevaClave = null la contraseña no cambia. Si sale bien, actualiza la sesión guardada.
     */
    suspend fun actualizarPerfil(nombre: String, nuevaClave: String?): ResultadoAuth {
        val actual = sesion.obtener()
            ?: return ResultadoAuth.Error("No hay una sesión activa. Inicia sesión de nuevo.")
        return try {
            val respuesta = api.actualizarPerfil(
                actual.id,
                PerfilRequest(nombre.trim(), nuevaClave)
            )
            val usuario = respuesta.body()
            if (respuesta.isSuccessful && usuario != null) {
                sesion.guardar(usuario)
                ResultadoAuth.Exito(usuario)
            } else {
                ResultadoAuth.Error(
                    mensajeDeError(respuesta, "No se pudo guardar el perfil. Revisa los datos.")
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoAuth.Error(mensajeDeFalla(e))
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

    private fun mensajeDeFalla(e: Exception): String =
        if (e is IOException) {
            "No se pudo conectar con el servidor. Revisa que el backend esté encendido."
        } else {
            "Ocurrió un error inesperado. Inténtalo de nuevo."
        }
}
