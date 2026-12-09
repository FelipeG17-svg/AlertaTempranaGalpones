package com.example.alertatempranagalpones.data.model

/**
 * Rol de un usuario. Es una clase abstracta: define QUÉ se puede preguntar a un rol
 * y cada subclase responde a su manera (herencia y polimorfismo).
 *
 * Quien usa un Rol solo llama a puedeEditarGalpones(), sin saber de qué rol se trata.
 */
abstract class Rol(val nombre: String, val etiqueta: String) {

    abstract fun puedeEditarGalpones(): Boolean

    abstract fun puedeGestionarUsuarios(): Boolean

    abstract fun puedeRegistrarAcciones(): Boolean

    companion object {
        /** Convierte el texto que manda el servidor (ej. "SUPERVISOR") en el objeto de rol. */
        fun desdeNombre(nombre: String?): Rol = when (nombre) {
            "ADMINISTRADOR" -> Administrador()
            "SUPERVISOR" -> Supervisor()
            "OPERARIO" -> Operario()
            // Cualquier valor desconocido recibe el rol con menos privilegios
            else -> Veterinario()
        }
    }
}

class Administrador : Rol("ADMINISTRADOR", "Administrador") {
    override fun puedeEditarGalpones() = true
    override fun puedeGestionarUsuarios() = true
    override fun puedeRegistrarAcciones() = true
}

class Supervisor : Rol("SUPERVISOR", "Supervisor") {
    override fun puedeEditarGalpones() = true
    override fun puedeGestionarUsuarios() = false
    override fun puedeRegistrarAcciones() = true
}

class Operario : Rol("OPERARIO", "Operario") {
    override fun puedeEditarGalpones() = false
    override fun puedeGestionarUsuarios() = false
    override fun puedeRegistrarAcciones() = true
}

class Veterinario : Rol("VETERINARIO", "Veterinario") {
    override fun puedeEditarGalpones() = false
    override fun puedeGestionarUsuarios() = false
    override fun puedeRegistrarAcciones() = false
}
