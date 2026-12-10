package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun nombreVacioOMuyCortoEsInvalido() {
        assertEquals("El nombre es obligatorio", Validaciones.nombre("   "))
        assertEquals("Debe tener al menos 3 caracteres", Validaciones.nombre("Al"))
    }

    @Test
    fun nombreMuyLargoEsInvalido() {
        assertEquals("No puede superar los 50 caracteres", Validaciones.nombre("a".repeat(51)))
    }

    @Test
    fun nombreNormalEsValido() {
        assertNull(Validaciones.nombre("Felipe Garrido"))
    }

    @Test
    fun correoSinFormatoEsInvalido() {
        assertEquals("El correo es obligatorio", Validaciones.correo(""))
        assertEquals("Ingresa un correo válido", Validaciones.correo("sin-arroba"))
        assertEquals("Ingresa un correo válido", Validaciones.correo("a@b"))
    }

    @Test
    fun correoConFormatoEsValido() {
        assertNull(Validaciones.correo("admin@galpones.cl"))
        assertNull(Validaciones.correo("  ana.perez@duoc.cl  "))
    }

    @Test
    fun claveDebeTenerEntreSeisYCincuentaCaracteres() {
        assertEquals("La contraseña es obligatoria", Validaciones.clave(""))
        assertEquals("Debe tener al menos 6 caracteres", Validaciones.clave("12345"))
        assertNull(Validaciones.clave("123456"))
        assertNull(Validaciones.clave("a".repeat(50)))
        assertEquals("No puede superar los 50 caracteres", Validaciones.clave("a".repeat(51)))
    }

    @Test
    fun confirmacionDebeCoincidirConLaClave() {
        assertEquals("Repite la contraseña", Validaciones.confirmacion("Clave123", ""))
        assertEquals("Las contraseñas no coinciden", Validaciones.confirmacion("Clave123", "Clave124"))
        assertNull(Validaciones.confirmacion("Clave123", "Clave123"))
    }

    @Test
    fun correoConPuntosSeguidosEnElDominioEsInvalido() {
        assertEquals("Ingresa un correo válido", Validaciones.correo("ana@galpones..cl"))
        assertEquals("Ingresa un correo válido", Validaciones.correo("ana@.galpones.cl"))
        assertEquals("Ingresa un correo válido", Validaciones.correo("ana..perez@galpones.cl"))
        assertNull(Validaciones.correo("ana@mail.galpones.cl"))
    }
}
