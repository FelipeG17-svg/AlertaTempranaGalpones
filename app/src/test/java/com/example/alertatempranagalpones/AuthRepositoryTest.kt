package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.data.local.AlmacenSesion
import com.example.alertatempranagalpones.data.model.LoginRequest
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.AuthApi
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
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

/** Sesión falsa en memoria: evita usar SharedPreferences (que necesita Android) en los tests. */
class AlmacenSesionFalso : AlmacenSesion {
    private var actual: Usuario? = null
    override fun guardar(usuario: Usuario) { actual = usuario }
    override fun obtener(): Usuario? = actual
    override fun cerrar() { actual = null }
}

class AuthRepositoryTest {

    private val api = mockk<AuthApi>()
    private val sesion = AlmacenSesionFalso()
    private val repositorio = AuthRepository(api, sesion)

    private val admin = Usuario(1, "Felipe Garrido", "admin@galpones.cl", "ADMINISTRADOR")

    @Test
    fun loginCorrectoDevuelveElUsuarioYGuardaLaSesion() = runTest {
        coEvery { api.login(any()) } returns Response.success(admin)

        val resultado = repositorio.iniciarSesion("admin@galpones.cl", "Admin123")

        assertTrue(resultado is ResultadoAuth.Exito)
        assertEquals(admin, (resultado as ResultadoAuth.Exito).usuario)
        assertEquals(admin, repositorio.usuarioActual())
    }

    @Test
    fun elCorreoSeEnviaEnMinusculasYSinEspacios() = runTest {
        coEvery { api.login(any()) } returns Response.success(admin)

        repositorio.iniciarSesion("  ADMIN@Galpones.cl ", "Admin123")

        coVerify { api.login(LoginRequest("admin@galpones.cl", "Admin123")) }
    }

    @Test
    fun loginIncorrectoMuestraElMensajeDelServidorYNoGuardaSesion() = runTest {
        val cuerpo = """{"mensaje":"Correo o contrasena incorrectos"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.login(any()) } returns Response.error(401, cuerpo)

        val resultado = repositorio.iniciarSesion("admin@galpones.cl", "Mala1234")

        assertTrue(resultado is ResultadoAuth.Error)
        assertEquals("Correo o contrasena incorrectos", (resultado as ResultadoAuth.Error).mensaje)
        assertNull(repositorio.usuarioActual())
    }

    @Test
    fun errorSinMensajeUsaElTextoPorDefecto() = runTest {
        val cuerpo = "{}".toResponseBody("application/json".toMediaType())
        coEvery { api.login(any()) } returns Response.error(400, cuerpo)

        val resultado = repositorio.iniciarSesion("admin@galpones.cl", "Admin123")

        assertEquals("Correo o contraseña incorrectos", (resultado as ResultadoAuth.Error).mensaje)
    }

    @Test
    fun sinConexionAvisaQueElBackendNoRespondeYNoGuardaSesion() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        val resultado = repositorio.iniciarSesion("admin@galpones.cl", "Admin123")

        assertTrue(resultado is ResultadoAuth.Error)
        assertTrue((resultado as ResultadoAuth.Error).mensaje.contains("No se pudo conectar"))
        assertNull(repositorio.usuarioActual())
    }

    @Test
    fun cerrarSesionBorraAlUsuarioActual() = runTest {
        coEvery { api.login(any()) } returns Response.success(admin)
        repositorio.iniciarSesion("admin@galpones.cl", "Admin123")

        repositorio.cerrarSesion()

        assertNull(repositorio.usuarioActual())
    }
}
