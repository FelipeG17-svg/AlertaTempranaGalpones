package com.example.alertatempranagalpones

import android.app.Application
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import com.example.alertatempranagalpones.viewmodel.PerfilViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    private val repositorio = mockk<AuthRepository>()
    private val ana = Usuario(5, "Ana Perez", "ana@galpones.cl", "OPERARIO")

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repositorio.usuarioActual() } returns ana
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel() = PerfilViewModel(mockk<Application>(relaxed = true), repositorio)

    @Test
    fun alAbrirMuestraLosDatosDelUsuarioConSesion() {
        val estado = crearViewModel().uiState.value

        assertEquals("Ana Perez", estado.nombre)
        assertEquals("ana@galpones.cl", estado.email)
        assertEquals("OPERARIO", estado.rol)
    }

    @Test
    fun sinSesionElPerfilQuedaVacio() {
        every { repositorio.usuarioActual() } returns null

        val estado = crearViewModel().uiState.value

        assertEquals("", estado.nombre)
        assertEquals("", estado.email)
    }

    @Test
    fun nombreVacioMuestraError() {
        val vm = crearViewModel()
        vm.onNombreChange("")

        assertEquals("El nombre es obligatorio", vm.uiState.value.errorNombre)
        assertFalse(vm.validarFormulario())
    }

    @Test
    fun laContrasenaEsOpcional() {
        val vm = crearViewModel()
        vm.onNombreChange("Ana Maria Perez")

        assertTrue(vm.validarFormulario())
        assertNull(vm.uiState.value.errorClave)
    }

    @Test
    fun siEscribeContrasenaDebeRepetirla() {
        val vm = crearViewModel()
        vm.onClaveChange("NuevaClave1")

        assertFalse(vm.validarFormulario())
        assertEquals("Repite la contraseña", vm.uiState.value.errorConfirmar)
    }

    @Test
    fun contrasenaCortaMuestraError() {
        val vm = crearViewModel()
        vm.onClaveChange("123")

        assertEquals("Debe tener al menos 6 caracteres", vm.uiState.value.errorClave)
    }

    @Test
    fun guardarSoloElNombreNoEnviaContrasena() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } returns
            ResultadoAuth.Exito(ana.copy(nombre = "Ana Maria Perez"))
        val vm = crearViewModel()
        vm.onNombreChange("Ana Maria Perez")

        vm.guardar()

        coVerify { repositorio.actualizarPerfil("Ana Maria Perez", null) }
        assertTrue(vm.uiState.value.guardado)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun guardarConContrasenaLaEnviaYLimpiaLosCampos() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } returns ResultadoAuth.Exito(ana)
        val vm = crearViewModel()
        vm.onClaveChange("NuevaClave1")
        vm.onConfirmarChange("NuevaClave1")

        vm.guardar()

        coVerify { repositorio.actualizarPerfil("Ana Perez", "NuevaClave1") }
        assertEquals("", vm.uiState.value.clave)
        assertEquals("", vm.uiState.value.confirmar)
    }

    @Test
    fun conErroresNoLlamaAlRepositorio() {
        val vm = crearViewModel()
        vm.onNombreChange("")

        vm.guardar()

        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any()) }
    }

    @Test
    fun siElServidorFallaMuestraElMensaje() {
        coEvery { repositorio.actualizarPerfil(any(), any()) } returns
            ResultadoAuth.Error("No se pudo conectar con el servidor. Revisa que el backend esté encendido.")
        val vm = crearViewModel()

        vm.guardar()

        assertEquals(
            "No se pudo conectar con el servidor. Revisa que el backend esté encendido.",
            vm.uiState.value.errorGeneral
        )
        assertFalse(vm.uiState.value.guardado)
    }

    @Test
    fun cerrarSesionLlamaAlRepositorio() {
        justRun { repositorio.cerrarSesion() }

        crearViewModel().cerrarSesion()

        verify { repositorio.cerrarSesion() }
    }
}
