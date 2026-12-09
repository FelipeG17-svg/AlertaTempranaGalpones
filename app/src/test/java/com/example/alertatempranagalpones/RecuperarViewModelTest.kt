package com.example.alertatempranagalpones

import android.app.Application
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.data.repository.ResultadoRecuperacion
import com.example.alertatempranagalpones.viewmodel.RecuperarViewModel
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarViewModelTest {

    private val repositorio = mockk<AuthRepository>()

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel() = RecuperarViewModel(mockk<Application>(relaxed = true), repositorio)

    @Test
    fun correoVacioNoEsValido() {
        val vm = crearViewModel()
        assertFalse(vm.validarFormulario())
        assertEquals("El correo es obligatorio", vm.uiState.value.errorCorreo)
    }

    @Test
    fun correoSinFormatoMuestraError() {
        val vm = crearViewModel()
        vm.onCorreoChange("correo-malo")
        assertEquals("Ingresa un correo válido", vm.uiState.value.errorCorreo)
    }

    @Test
    fun correoInvalidoNoConsultaAlServidor() = runTest {
        val vm = crearViewModel()
        vm.onCorreoChange("correo-malo")

        vm.recuperar()

        coVerify(exactly = 0) { repositorio.recuperarClave(any()) }
    }

    @Test
    fun recuperacionCorrectaMuestraLaContrasenaTemporal() = runTest {
        coEvery { repositorio.recuperarClave("admin@galpones.cl") } returns
            ResultadoRecuperacion.Exito("Ab12Cd34")
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")

        vm.recuperar()

        assertEquals("Ab12Cd34", vm.uiState.value.contrasenaTemporal)
        assertFalse(vm.uiState.value.cargando)
        assertNull(vm.uiState.value.errorGeneral)
    }

    @Test
    fun correoInexistenteMuestraElMensajeDelServidor() = runTest {
        coEvery { repositorio.recuperarClave(any()) } returns
            ResultadoRecuperacion.Error("No existe una cuenta con ese correo")
        val vm = crearViewModel()
        vm.onCorreoChange("nadie@galpones.cl")

        vm.recuperar()

        assertNull(vm.uiState.value.contrasenaTemporal)
        assertEquals("No existe una cuenta con ese correo", vm.uiState.value.errorGeneral)
    }

    @Test
    fun alEscribirDeNuevoDesapareceLaContrasenaTemporal() = runTest {
        coEvery { repositorio.recuperarClave(any()) } returns ResultadoRecuperacion.Exito("Ab12Cd34")
        val vm = crearViewModel()
        vm.onCorreoChange("admin@galpones.cl")
        vm.recuperar()

        vm.onCorreoChange("otro@galpones.cl")

        assertNull(vm.uiState.value.contrasenaTemporal)
    }
}
