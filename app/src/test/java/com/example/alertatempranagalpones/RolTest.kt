package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.data.model.Administrador
import com.example.alertatempranagalpones.data.model.Operario
import com.example.alertatempranagalpones.data.model.Rol
import com.example.alertatempranagalpones.data.model.Supervisor
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.model.Veterinario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    @Test
    fun desdeNombreDevuelveLaSubclaseCorrecta() {
        assertTrue(Rol.desdeNombre("ADMINISTRADOR") is Administrador)
        assertTrue(Rol.desdeNombre("SUPERVISOR") is Supervisor)
        assertTrue(Rol.desdeNombre("OPERARIO") is Operario)
        assertTrue(Rol.desdeNombre("VETERINARIO") is Veterinario)
    }

    @Test
    fun nombreDesconocidoRecibeElRolConMenosPrivilegios() {
        val rol = Rol.desdeNombre("INVENTADO")
        assertTrue(rol is Veterinario)
        assertFalse(rol.puedeEditarGalpones())
        assertFalse(rol.puedeRegistrarAcciones())
        assertFalse(Rol.desdeNombre(null).puedeGestionarUsuarios())
    }

    @Test
    fun cadaRolRespondeDistintoALaMismaPregunta() {
        // Polimorfismo: se llama al mismo método en objetos de distintas clases
        val roles: List<Rol> = listOf(Administrador(), Supervisor(), Operario(), Veterinario())

        assertEquals(listOf(true, true, false, false), roles.map { it.puedeEditarGalpones() })
        assertEquals(listOf(true, false, false, false), roles.map { it.puedeGestionarUsuarios() })
        assertEquals(listOf(true, true, true, false), roles.map { it.puedeRegistrarAcciones() })
    }

    @Test
    fun cadaRolTieneSuNombreYEtiqueta() {
        assertEquals("ADMINISTRADOR", Administrador().nombre)
        assertEquals("Supervisor", Supervisor().etiqueta)
    }

    @Test
    fun usuarioObtieneSuRolDesdeElTextoDelServidor() {
        val usuario = Usuario(2, "Sofía", "supervisor@galpones.cl", "SUPERVISOR")
        assertTrue(usuario.obtenerRol() is Supervisor)
        assertTrue(usuario.obtenerRol().puedeEditarGalpones())
    }
}
