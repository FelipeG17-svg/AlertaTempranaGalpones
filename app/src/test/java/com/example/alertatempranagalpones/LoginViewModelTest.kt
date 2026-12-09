package com.example.alertatempranagalpones

import android.app.Application
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import com.example.alertatempranagalpones.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val repositorio = mockk<AuthRepository>()

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel() = LoginViewModel(mockk<Application>(relaxed = true), repositorio)

    @Test
    fun correoVacioNoMuestraErrorMientrasSeEscribe() {
        val vm = crearViewModel()
        vm.onCorreoChange("")
        assertNull(vm.uiState.value.errorCorreo)
    }

    @Test
    fun correoSinFormatoMuestraError() {
        val vm = crearViewModel()
        vm.onCorreoChange("correo-malo")
        assertEquals("Ingresa un correo válido", vm.uiState.value.errorCorreo)
    }

    @Test
    fun correoValidoNoMuestraError() {
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")
        assertNull(vm.uiState.value.errorCorreo)
    }

    @Test
    fun claveCortaMuestraError() {
        val vm = crearViewModel()
        vm.onClaveChange("123")
        assertEquals("Debe tener al menos 6 caracteres", vm.uiState.value.errorClave)
    }

    @Test
    fun claveDeSeisCaracteresEsValida() {
        val vm = crearViewModel()
        vm.onClaveChange("123456")
        assertNull(vm.uiState.value.errorClave)
        assertEquals("123456", vm.uiState.value.clave)
    }

    @Test
    fun alternarVisibilidadCambiaElEstado() {
        val vm = crearViewModel()
        assertFalse(vm.uiState.value.claveVisible)
        vm.alternarVisibilidadClave()
        assertTrue(vm.uiState.value.claveVisible)
        vm.alternarVisibilidadClave()
        assertFalse(vm.uiState.value.claveVisible)
    }

    @Test
    fun formularioVacioNoEsValidoYMuestraErrores() {
        val vm = crearViewModel()
        val valido = vm.validarFormulario()
        assertFalse(valido)
        assertEquals("El correo es obligatorio", vm.uiState.value.errorCorreo)
        assertEquals("La contraseña es obligatoria", vm.uiState.value.errorClave)
    }

    @Test
    fun loginCorrectoAvisaConElUsuario() = runTest {
        val usuario = Usuario(1, "Felipe Garrido", "admin@galpones.cl", "ADMINISTRADOR")
        coEvery { repositorio.iniciarSesion("admin@galpones.cl", "Admin123") } returns
            ResultadoAuth.Exito(usuario)
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")
        vm.onClaveChange("Admin123")

        var recibido: Usuario? = null
        vm.iniciarSesion { recibido = it }

        assertEquals(usuario, recibido)
        assertFalse(vm.uiState.value.cargando)
        assertNull(vm.uiState.value.errorGeneral)
    }

    @Test
    fun loginConErrorMuestraElMensajeYNoAvanza() = runTest {
        coEvery { repositorio.iniciarSesion(any(), any()) } returns
            ResultadoAuth.Error("Correo o contrasena incorrectos")
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")
        vm.onClaveChange("Mala1234")

        var avanzo = false
        vm.iniciarSesion { avanzo = true }

        assertFalse(avanzo)
        assertFalse(vm.uiState.value.cargando)
        assertEquals("Correo o contrasena incorrectos", vm.uiState.value.errorGeneral)
    }

    @Test
    fun formularioInvalidoNoConsultaAlServidor() = runTest {
        val vm = crearViewModel()
        vm.onCorreoChange("correo-malo")
        vm.onClaveChange("123")

        vm.iniciarSesion { }

        coVerify(exactly = 0) { repositorio.iniciarSesion(any(), any()) }
    }

    @Test
    fun alEscribirDeNuevoDesapareceElErrorDelServidor() = runTest {
        coEvery { repositorio.iniciarSesion(any(), any()) } returns ResultadoAuth.Error("Error")
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")
        vm.onClaveChange("Mala1234")
        vm.iniciarSesion { }

        vm.onClaveChange("Admin123")

        assertNull(vm.uiState.value.errorGeneral)
    }
}
