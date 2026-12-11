package com.example.alertatempranagalpones

import com.example.alertatempranagalpones.util.FotoGalpon
import org.junit.Assert.assertEquals
import org.junit.Test

class FotoGalponTest {

    @Test
    fun cadaGalponTieneSuPropioArchivo() {
        assertEquals("galpon_7.jpg", FotoGalpon.nombreArchivo(7))
        assertEquals("galpon_12.jpg", FotoGalpon.nombreArchivo(12))
    }

    @Test
    fun unaFotoPequenaNoSeReduce() {
        assertEquals(1, FotoGalpon.calcularMuestreo(800))
        assertEquals(1, FotoGalpon.calcularMuestreo(2000))
    }

    @Test
    fun unaFotoGrandeSeReduceEnPotenciasDeDos() {
        assertEquals(2, FotoGalpon.calcularMuestreo(2048))
        assertEquals(4, FotoGalpon.calcularMuestreo(4096))
        assertEquals(8, FotoGalpon.calcularMuestreo(8200))
    }

    @Test
    fun elAnchoResultanteNuncaBajaDelMaximo() {
        val ancho = 4032
        val muestreo = FotoGalpon.calcularMuestreo(ancho, maximo = 1024)
        assertEquals(true, ancho / muestreo >= 1024)
    }
}
