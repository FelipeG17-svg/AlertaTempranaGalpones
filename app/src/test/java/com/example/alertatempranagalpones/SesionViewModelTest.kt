package com.example.alertatempranagalpones

import android.app.Application
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.repository.AuthRepository
import com.example.alertatempranagalpones.viewmodel.SesionViewModel
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SesionViewModelTest {

    private val repositorio = mockk<AuthRepository>()

    private fun crear(rol: String?): SesionViewModel {
        every { repositorio.usuarioActual() } returns
            rol?.let { Usuario(1, "Persona Prueba", "persona@galpones.cl", it) }
        return SesionViewModel(mockk<Application>(relaxed = true), repositorio)
    }

    @Test
    fun administradorPuedeTodo() {
        val rol = crear("ADMINISTRADOR").rol

        assertTrue(rol.puedeEditarGalpones())
        assertTrue(rol.puedeGestionarUsuarios())
        assertTrue(rol.puedeRegistrarAcciones())
    }

    @Test
    fun supervisorEditaYRegistraPeroNoGestionaUsuarios() {
        val rol = crear("SUPERVISOR").rol

        assertTrue(rol.puedeEditarGalpones())
        assertFalse(rol.puedeGestionarUsuarios())
        assertTrue(rol.puedeRegistrarAcciones())
    }

    @Test
    fun operarioSoloRegistraAcciones() {
        val rol = crear("OPERARIO").rol

        assertFalse(rol.puedeEditarGalpones())
        assertFalse(rol.puedeGestionarUsuarios())
        assertTrue(rol.puedeRegistrarAcciones())
    }

    @Test
    fun veterinarioSoloConsulta() {
        val rol = crear("VETERINARIO").rol

        assertFalse(rol.puedeEditarGalpones())
        assertFalse(rol.puedeGestionarUsuarios())
        assertFalse(rol.puedeRegistrarAcciones())
    }

    @Test
    fun sinSesionNoTieneNingunPrivilegio() {
        val vm = crear(null)

        assertNull(vm.usuario)
        assertFalse(vm.rol.puedeEditarGalpones())
        assertFalse(vm.rol.puedeRegistrarAcciones())
    }

    @Test
    fun elRolExponeSuEtiquetaParaLaPantalla() {
        assertEquals("Supervisor", crear("SUPERVISOR").rol.etiqueta)
    }
}
