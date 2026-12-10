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

/** Cuerpo de la petición de registro. Todo usuario nuevo entra con el rol Operario. */
data class RegistroRequest(
    val nombre: String,
    val email: String,
    val contrasena: String
)

/** Cuerpo de la petición de recuperación de contraseña. */
data class RecuperarRequest(
    val email: String
)

/** Respuesta del servidor con la contraseña temporal generada. */
data class RecuperarRespuesta(
    val mensaje: String? = null,
    val contrasenaTemporal: String = ""
)

/** Cuerpo de la petición para modificar el perfil. Si la contraseña es null, no se cambia. */
data class PerfilRequest(
    val nombre: String,
    val contrasena: String? = null
)
