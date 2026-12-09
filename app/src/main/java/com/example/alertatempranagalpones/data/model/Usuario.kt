package com.example.alertatempranagalpones.data.model

/** Usuario tal como lo devuelve el microservicio (nunca incluye la contraseña). */
data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
) {
    /** Objeto de rol (Administrador, Supervisor, Operario o Veterinario) de este usuario. */
    fun obtenerRol(): Rol = Rol.desdeNombre(rol)
}

/** Cuerpo de la petición de inicio de sesión: los nombres coinciden con el backend. */
data class LoginRequest(
    val email: String,
    val contrasena: String
)

/** Cuerpo de error del servidor, por ejemplo {"mensaje":"Correo o contrasena incorrectos"}. */
data class MensajeError(
    val mensaje: String? = null
)
