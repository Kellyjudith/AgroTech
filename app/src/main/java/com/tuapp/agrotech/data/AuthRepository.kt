package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: String
)

object AuthRepository {
    const val MIN_PASSWORD = 8

    private val users = mutableListOf(
        User("1", "Carlos Mendoza", "admin@agrotech.com", "123456", "Administrador")
    )

    var currentUser by mutableStateOf<User?>(null)
        private set

    // Último usuario que inició sesión; sirve para entrar con PIN o huella
    private var lastUser: User? = null

    // null = sin PIN configurado
    var pin: String? = null
    var biometricEnabled: Boolean = false

    fun login(email: String, password: String): Boolean {
        val u = users.find { it.email.equals(email, ignoreCase = true) && it.password == password }
        currentUser = u
        if (u != null) lastUser = u
        return u != null
    }

    /** Entrada rápida con PIN o huella. Devuelve false si nunca hubo sesión. */
    fun restoreSession(): Boolean {
        if (currentUser == null) currentUser = lastUser
        return currentUser != null
    }

    fun logout() {
        currentUser = null
    }

    fun register(name: String, email: String, password: String, role: String): Boolean {
        if (emailExists(email)) return false
        users.add(User((users.size + 1).toString(), name, email, password, role))
        return true
    }

    fun emailExists(email: String) = users.any { it.email.equals(email, ignoreCase = true) }

    /** Devuelve null si salió bien, o el mensaje de error. */
    fun resetPassword(email: String, newPassword: String): String? {
        if (newPassword.length < MIN_PASSWORD) {
            return "La contraseña debe tener mínimo $MIN_PASSWORD caracteres"
        }
        val i = users.indexOfFirst { it.email.equals(email, ignoreCase = true) }
        if (i < 0) return "No encontramos ese correo"
        users[i] = users[i].copy(password = newPassword)
        return null
    }

    fun checkPin(input: String) = pin == null || pin == input

    /** Devuelve null si salió bien, o el mensaje de error. */
    fun updateProfile(name: String, email: String): String? {
        val cu = currentUser ?: return "No hay sesión activa"
        if (users.any { it.id != cu.id && it.email.equals(email, ignoreCase = true) }) {
            return "Ese correo ya está en uso"
        }
        val updated = cu.copy(name = name, email = email)
        val i = users.indexOfFirst { it.id == cu.id }
        if (i >= 0) users[i] = updated
        currentUser = updated
        lastUser = updated
        return null
    }

    /** Devuelve null si salió bien, o el mensaje de error. */
    fun changePassword(current: String, new: String): String? {
        val cu = currentUser ?: return "No hay sesión activa"
        if (cu.password != current) return "La contraseña actual es incorrecta"
        if (new.length < MIN_PASSWORD) return "La nueva contraseña debe tener mínimo $MIN_PASSWORD caracteres"
        val updated = cu.copy(password = new)
        val i = users.indexOfFirst { it.id == cu.id }
        if (i >= 0) users[i] = updated
        currentUser = updated
        lastUser = updated
        return null
    }
}