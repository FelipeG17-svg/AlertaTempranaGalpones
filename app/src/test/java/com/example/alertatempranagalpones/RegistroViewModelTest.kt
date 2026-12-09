package com.example.alertatempranagalpones

import android.app.Application
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoAuth
import com.example.alertatempranagalpones.viewmodel.RegistroViewModel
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
class RegistroViewModelTest {

    private val repositorio = mockk<AuthRepository>()

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel() = RegistroViewModel(mockk<Application>(relaxed = true), repositorio)

    private fun RegistroViewModel.llenarBien() {
        onNombreChange("Ana Perez")
        onCorreoChange("ana@galpones.cl")
        onClaveChange("Clave123")
        onConfirmarChange("Clave123")
    }

    @Test
    fun formularioVacioMuestraTodosLosErrores() {
        val vm = crearViewModel()

        assertFalse(vm.validarFormulario())

        val estado = vm.uiState.value
        assertEquals("El nombre es obligatorio", estado.errorNombre)
        assertEquals("El correo es obligatorio", estado.errorCorreo)
        assertEquals("La contraseña es obligatoria", estado.errorClave)
        assertEquals("Repite la contraseña", estado.errorConfirmar)
    }

    @Test
    fun camposVaciosNoMuestranErrorMientrasSeEscribe() {
        val vm = crearViewModel()
        vm.onNombreChange("")
        vm.onCorreoChange("")
        vm.onClaveChange("")
        vm.onConfirmarChange("")

        val estado = vm.uiState.value
        assertNull(estado.errorNombre)
        assertNull(estado.errorCorreo)
        assertNull(estado.errorClave)
        assertNull(estado.errorConfirmar)
    }

    @Test
    fun clavesDistintasMuestranError() {
        val vm = crearViewModel()
        vm.onClaveChange("Clave123")
        vm.onConfirmarChange("Otra1234")

        assertEquals("Las contraseñas no coinciden", vm.uiState.value.errorConfirmar)
    }

    @Test
    fun cambiarLaClaveVuelveAComprobarLaConfirmacion() {
        val vm = crearViewModel()
        vm.onClaveChange("Clave123")
        vm.onConfirmarChange("Clave123")
        assertNull(vm.uiState.value.errorConfirmar)

        vm.onClaveChange("Distinta99")

        assertEquals("Las contraseñas no coinciden", vm.uiState.value.errorConfirmar)
    }

    @Test
    fun correoSinFormatoMuestraError() {
        val vm = crearViewModel()
        vm.onCorreoChange("correo-malo")
        assertEquals("Ingresa un correo válido", vm.uiState.value.errorCorreo)
    }

    @Test
    fun alternarVisibilidadCambiaElEstado() {
        val vm = crearViewModel()
        assertFalse(vm.uiState.value.claveVisible)
        vm.alternarVisibilidadClave()
        assertTrue(vm.uiState.value.claveVisible)
    }

    @Test
    fun registroCorrectoMarcaLaCuentaComoCreada() = runTest {
        val usuario = Usuario(7, "Ana Perez", "ana@galpones.cl", "OPERARIO")
        coEvery { repositorio.registrar("Ana Perez", "ana@galpones.cl", "Clave123") } returns
            ResultadoAuth.Exito(usuario)
        val vm = crearViewModel()
        vm.llenarBien()

        vm.registrar()

        assertTrue(vm.uiState.value.registrado)
        assertFalse(vm.uiState.value.cargando)
        assertNull(vm.uiState.value.errorGeneral)
    }

    @Test
    fun correoRepetidoMuestraElMensajeDelServidor() = runTest {
        coEvery { repositorio.registrar(any(), any(), any()) } returns
            ResultadoAuth.Error("Ese correo ya esta registrado")
        val vm = crearViewModel()
        vm.llenarBien()

        vm.registrar()

        assertFalse(vm.uiState.value.registrado)
        assertFalse(vm.uiState.value.cargando)
        assertEquals("Ese correo ya esta registrado", vm.uiState.value.errorGeneral)
    }

    @Test
    fun formularioInvalidoNoConsultaAlServidor() = runTest {
        val vm = crearViewModel()
        vm.onNombreChange("Ana Perez")
        vm.onCorreoChange("correo-malo")

        vm.registrar()

        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any()) }
    }

    @Test
    fun alEscribirDeNuevoDesapareceElErrorDelServidor() = runTest {
        coEvery { repositorio.registrar(any(), any(), any()) } returns ResultadoAuth.Error("Error")
        val vm = crearViewModel()
        vm.llenarBien()
        vm.registrar()

        vm.onNombreChange("Ana Maria Perez")

        assertNull(vm.uiState.value.errorGeneral)
    }
}
