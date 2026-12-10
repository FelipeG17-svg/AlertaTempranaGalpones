package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.data.model.PerfilRequest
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
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class AuthRepositoryPerfilTest {

    private val api = mockk<AuthApi>()
    private val sesion = AlmacenSesionFalso()
    private val repositorio = AuthRepository(api, sesion)

    private val ana = Usuario(5, "Ana Perez", "ana@galpones.cl", "OPERARIO")

    @Test
    fun sinSesionNoLlamaAlServidor() = runTest {
        val resultado = repositorio.actualizarPerfil("Nuevo Nombre", null)

        assertTrue(resultado is ResultadoAuth.Error)
        assertEquals(
            "No hay una sesión activa. Inicia sesión de nuevo.",
            (resultado as ResultadoAuth.Error).mensaje
        )
        coVerify(exactly = 0) { api.actualizarPerfil(any(), any()) }
    }

    @Test
    fun cambiarSoloElNombreNoEnviaContrasenaYActualizaLaSesion() = runTest {
        sesion.guardar(ana)
        val actualizada = ana.copy(nombre = "Ana Maria Perez")
        coEvery { api.actualizarPerfil(5, any()) } returns Response.success(actualizada)

        val resultado = repositorio.actualizarPerfil("  Ana Maria Perez ", null)

        assertTrue(resultado is ResultadoAuth.Exito)
        coVerify { api.actualizarPerfil(5, PerfilRequest("Ana Maria Perez", null)) }
        assertEquals("Ana Maria Perez", repositorio.usuarioActual()?.nombre)
    }

    @Test
    fun cambiarLaContrasenaLaEnviaAlServidor() = runTest {
        sesion.guardar(ana)
        coEvery { api.actualizarPerfil(5, any()) } returns Response.success(ana)

        repositorio.actualizarPerfil("Ana Perez", "NuevaClave1")

        coVerify { api.actualizarPerfil(5, PerfilRequest("Ana Perez", "NuevaClave1")) }
    }

    @Test
    fun siElServidorRechazaMuestraUnMensajeYNoCambiaLaSesion() = runTest {
        sesion.guardar(ana)
        val cuerpo = "{}".toResponseBody("application/json".toMediaType())
        coEvery { api.actualizarPerfil(5, any()) } returns Response.error(400, cuerpo)

        val resultado = repositorio.actualizarPerfil("Otro Nombre", null)

        assertEquals(
            "No se pudo guardar el perfil. Revisa los datos.",
            (resultado as ResultadoAuth.Error).mensaje
        )
        assertEquals("Ana Perez", repositorio.usuarioActual()?.nombre)
    }

    @Test
    fun sinConexionAvisaQueElBackendEstaApagado() = runTest {
        sesion.guardar(ana)
        coEvery { api.actualizarPerfil(any(), any()) } throws IOException("sin red")

        val resultado = repositorio.actualizarPerfil("Ana Perez", null)

        assertEquals(
            "No se pudo conectar con el servidor. Revisa que el backend esté encendido.",
            (resultado as ResultadoAuth.Error).mensaje
        )
    }

    @Test
    fun cerrarSesionBorraElUsuarioGuardado() {
        sesion.guardar(ana)

        repositorio.cerrarSesion()

        assertEquals(null, repositorio.usuarioActual())
    }
}
