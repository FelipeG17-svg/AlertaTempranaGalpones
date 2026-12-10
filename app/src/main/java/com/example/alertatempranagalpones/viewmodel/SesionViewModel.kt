package com.example.alertatempranagalpones.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.alertatempranagalpones.data.local.AlmacenSesionPrefs
import com.example.alertatempranagalpones.data.model.Rol
import com.example.alertatempranagalpones.data.model.Usuario
import com.example.alertatempranagalpones.data.remote.RetrofitClient
import com.example.alertatempranagalpones.data.repository.AuthRepository

/**
 * Le dice a las pantallas quién inició sesión y qué rol tiene.
 * Las pantallas solo preguntan rol.puedeEditarGalpones(), etc., sin saber de qué rol se trata:
 * cada subclase de Rol responde distinto (polimorfismo).
 */
class SesionViewModel(
    application: Application,
    repositorio: AuthRepository
) : AndroidViewModel(application) {

    // Constructor que usa la app: arma el repositorio real
    constructor(application: Application) : this(
        application,
        AuthRepository(RetrofitClient.authApi, AlmacenSesionPrefs(application))
    )

    val usuario: Usuario? = repositorio.usuarioActual()

    // Sin sesión, o con un rol desconocido, se aplica el rol con menos privilegios
    val rol: Rol = Rol.desdeNombre(usuario?.rol)
}
