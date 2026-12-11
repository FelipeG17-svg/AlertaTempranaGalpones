package com.example.alertatempranagalpones.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/**
 * Recurso nativo: cámara. La foto de cada galpón se guarda en el almacenamiento interno de la
 * app (carpeta "fotos"), y se le entrega a la cámara mediante un FileProvider, que es la forma
 * segura de compartir un archivo sin exponer su ruta real.
 */
object FotoGalpon {

    private const val CARPETA = "fotos"
    private const val ANCHO_MAXIMO = 1024

    fun nombreArchivo(galponId: Long): String = "galpon_$galponId.jpg"

    /** Cuánto reducir la imagen al cargarla, para no gastar memoria con fotos de varios megapíxeles. */
    fun calcularMuestreo(ancho: Int, maximo: Int = ANCHO_MAXIMO): Int {
        var muestreo = 1
        while (ancho / (muestreo * 2) >= maximo) muestreo *= 2
        return muestreo
    }

    private fun archivo(context: Context, galponId: Long): File {
        val carpeta = File(context.filesDir, CARPETA).apply { mkdirs() }
        return File(carpeta, nombreArchivo(galponId))
    }

    /** Dirección donde la cámara debe guardar la foto de este galpón. */
    fun uriPara(context: Context, galponId: Long): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo(context, galponId))

    /** Carga la foto guardada (reducida y bien orientada), o null si el galpón aún no tiene. */
    fun cargar(context: Context, galponId: Long): Bitmap? {
        val foto = archivo(context, galponId)
        if (!foto.exists() || foto.length() == 0L) return null

        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(foto.absolutePath, limites)
        if (limites.outWidth <= 0) return null

        val opciones = BitmapFactory.Options().apply {
            inSampleSize = calcularMuestreo(limites.outWidth)
        }
        val bitmap = BitmapFactory.decodeFile(foto.absolutePath, opciones) ?: return null

        val grados = gradosDeRotacion(foto)
        if (grados == 0f) return bitmap
        val matriz = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }

    // Algunas cámaras guardan la foto "acostada" y anotan la rotación en los datos EXIF
    private fun gradosDeRotacion(foto: File): Float = try {
        when (
            ExifInterface(foto.absolutePath)
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } catch (e: IOException) {
        0f
    }
}
