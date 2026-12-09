package com.example.alertatempranagalpones.data.local

import android.content.Context
import com.example.alertatempranagalpones.data.model.Usuario

/** Dónde se guarda quién inició sesión. Es una interfaz para poder usar una versión falsa en los tests. */
interface AlmacenSesion {
    fun guardar(usuario: Usuario)
    fun obtener(): Usuario?
    fun cerrar()
}

/** Implementación real: guarda la sesión en el almacenamiento local del teléfono (SharedPreferences). */
class AlmacenSesionPrefs(context: Context) : AlmacenSesion {

    private val prefs = context.applicationContext
        .getSharedPreferences("sesion", Context.MODE_PRIVATE)

    override fun guardar(usuario: Usuario) {
        prefs.edit()
            .putLong("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .putString("email", usuario.email)
            .putString("rol", usuario.rol)
            .apply()
    }

    override fun obtener(): Usuario? {
        val id = prefs.getLong("id", -1L)
        if (id < 0) return null
        return Usuario(
            id = id,
            nombre = prefs.getString("nombre", "") ?: "",
            email = prefs.getString("email", "") ?: "",
            rol = prefs.getString("rol", "") ?: ""
        )
    }

    override fun cerrar() {
        prefs.edit().clear().apply()
    }
}
