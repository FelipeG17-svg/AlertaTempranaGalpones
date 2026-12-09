package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.data.model.RecuperarRequest
import com.example.alertatempranagalpones.data.model.RecuperarRespuesta
import com.example.alertatempranagalpones.data.model.RegistroRequest
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.AuthApi
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import com.example.alertatempranagalpones.data.repository.ResultadoRecuperacion
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class AuthRepositoryRegistroTest {

    private val api = mockk<AuthApi>()
    private val sesion = AlmacenSesionFalso()
    private val repositorio = AuthRepository(api, sesion)

    private fun cuerpoJson(texto: String) = texto.toResponseBody("application/json".toMediaType())

    @Test
    fun registroCorrectoDevuelveElUsuarioNuevoSinIniciarSesion() = runTest {
        val nuevo = Usuario(9, "Ana Perez", "ana@galpones.cl", "OPERARIO")
        coEvery { api.registrar(any()) } returns Response.success(nuevo)

        val resultado = repositorio.registrar("Ana Perez", "ana@galpones.cl", "Clave123")

        assertTrue(resultado is ResultadoAuth.Exito)
        assertEquals(nuevo, (resultado as ResultadoAuth.Exito).usuario)
        // Registrarse no deja la sesión abierta: después se vuelve al login
        assertNull(repositorio.usuarioActual())
    }

    @Test
    fun elRegistroEnviaNombreLimpioYCorreoEnMinusculas() = runTest {
        coEvery { api.registrar(any()) } returns
            Response.success(Usuario(9, "Ana Perez", "ana@galpones.cl", "OPERARIO"))

        repositorio.registrar("  Ana Perez ", " ANA@Galpones.cl ", "Clave123")

        coVerify { api.registrar(RegistroRequest("Ana Perez", "ana@galpones.cl", "Clave123")) }
    }

    @Test
    fun correoRepetidoMuestraElMensajeDelServidor() = runTest {
        val cuerpo = cuerpoJson("""{"mensaje":"Ese correo ya esta registrado"}""")
        coEvery { api.registrar(any()) } returns Response.error(409, cuerpo)

        val resultado = repositorio.registrar("Ana Perez", "ana@galpones.cl", "Clave123")

        assertEquals("Ese correo ya esta registrado", (resultado as ResultadoAuth.Error).mensaje)
    }

    @Test
    fun registroSinConexionAvisaQueElBackendNoResponde() = runTest {
        coEvery { api.registrar(any()) } throws IOException("sin red")

        val resultado = repositorio.registrar("Ana Perez", "ana@galpones.cl", "Clave123")

        assertTrue((resultado as ResultadoAuth.Error).mensaje.contains("No se pudo conectar"))
    }

    @Test
    fun recuperacionCorrectaDevuelveLaContrasenaTemporal() = runTest {
        coEvery { api.recuperar(any()) } returns
            Response.success(RecuperarRespuesta("Contrasena temporal generada", "Ab12Cd34"))

        val resultado = repositorio.recuperarClave("admin@galpones.cl")

        assertTrue(resultado is ResultadoRecuperacion.Exito)
        assertEquals("Ab12Cd34", (resultado as ResultadoRecuperacion.Exito).contrasenaTemporal)
    }

    @Test
    fun laRecuperacionEnviaElCorreoEnMinusculas() = runTest {
        coEvery { api.recuperar(any()) } returns Response.success(RecuperarRespuesta("ok", "Ab12Cd34"))

        repositorio.recuperarClave(" ADMIN@Galpones.cl ")

        coVerify { api.recuperar(RecuperarRequest("admin@galpones.cl")) }
    }

    @Test
    fun correoInexistenteMuestraElMensajeDelServidor() = runTest {
        val cuerpo = cuerpoJson("""{"mensaje":"No existe una cuenta con ese correo"}""")
        coEvery { api.recuperar(any()) } returns Response.error(404, cuerpo)

        val resultado = repositorio.recuperarClave("nadie@galpones.cl")

        assertEquals(
            "No existe una cuenta con ese correo",
            (resultado as ResultadoRecuperacion.Error).mensaje
        )
    }

    @Test
    fun recuperacionSinConexionAvisaQueElBackendNoResponde() = runTest {
        coEvery { api.recuperar(any()) } throws IOException("sin red")

        val resultado = repositorio.recuperarClave("admin@galpones.cl")

        assertTrue((resultado as ResultadoRecuperacion.Error).mensaje.contains("No se pudo conectar"))
    }
}
