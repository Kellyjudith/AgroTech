package com.tuapp.agrotech.data

import  androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.security.MessageDigest
import com.tuapp.agrotech.ui.common.tr

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val phone: String = "",
    val location: String = "",
    val photoBase64: String = ""
)

/**
 * Autenticación con Firebase Authentication (correo y contraseña).
 * Los datos del perfil se guardan en Firestore, colección "users", documento = uid:
 *   name, email, role, phone, location
 *
 * La sesión de Firebase se conserva al cerrar la app. Al abrirla de nuevo, si hay sesión,
 * se pide la huella o el PIN (si están activados) antes de entrar.
 *
 * Todas las operaciones son asíncronas: avisan con onResult(null) si salieron bien,
 * o con el mensaje de error en español (pásalo por tr() para mostrarlo traducido).
 */
object AuthRepository {
    const val MIN_PASSWORD = 8

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private fun userDoc(uid: String) = db.collection("users").document(uid)

    var currentUser by mutableStateOf<User?>(null)
        private set

    /** true si Firebase tiene una sesión guardada en este teléfono. */
    val hasSession: Boolean get() = auth.currentUser != null
    private fun matchesRole(target: String, englishAlias: String? = null): Boolean {
        val role = currentUser?.role?.trim().orEmpty()
        if (role.isEmpty()) return false
        return role.equals(target, ignoreCase = true) ||
                role.equals(tr(target), ignoreCase = true) ||
                (englishAlias != null && role.equals(englishAlias, ignoreCase = true))
    }

    val isAdmin: Boolean
        get() = matchesRole("Administrador", "Administrator")

    val isSupervisor: Boolean
        get() = matchesRole("Supervisor")

    val canDeleteAnimals: Boolean
        get() = isAdmin || isSupervisor

    val canManageStaff: Boolean
        get() = isAdmin || isSupervisor

    val canDeleteStaff: Boolean
        get() = isAdmin

    // ---------------- Huella y PIN (guardados en el teléfono) ----------------

    var biometricEnabled: Boolean
        get() = AppPrefs.getBoolean("biometric_enabled")
        set(value) = AppPrefs.putBoolean("biometric_enabled", value)

    /**
     * Devuelve algo distinto de null si hay PIN configurado (es el hash, nunca el PIN real).
     * Asignar un PIN de 4 dígitos lo guarda; asignar null lo quita.
     */
    var pin: String?
        get() = AppPrefs.getString("pin_hash")
        set(value) = AppPrefs.putString("pin_hash", value?.let { hash(it) })

    fun checkPin(input: String): Boolean {
        val saved = AppPrefs.getString("pin_hash") ?: return false
        return saved == hash(input)
    }

    private fun hash(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("agrotech:$text".toByteArray())
            .joinToString("") { "%02x".format(it) }

    // ---------------- Sesión ----------------

    /** Carga el perfil del usuario con sesión guardada. Devuelve false si no hay sesión. */
    fun restoreSession(onLoaded: () -> Unit = {}): Boolean {
        val fu = auth.currentUser ?: return false
        AnimalRepository.startListening()
        WorkerRepository.startListening()
        if (currentUser?.id != fu.uid) loadProfile(onLoaded) else onLoaded()
        return true
    }

    private fun loadProfile(onDone: () -> Unit = {}) {
        val fu = auth.currentUser ?: return onDone()
        // Mientras llega el perfil se muestra el correo, para no dejar la pantalla vacía
        if (currentUser?.id != fu.uid) {
            currentUser = User(fu.uid, fu.displayName ?: fu.email?.substringBefore("@") ?: "", fu.email ?: "", "")
        }
        userDoc(fu.uid).get()
            .addOnSuccessListener { d ->
                currentUser = User(
                    id = fu.uid,
                    name = d.getString("name") ?: currentUser?.name ?: "",
                    email = fu.email ?: d.getString("email") ?: "",
                    role = d.getString("role") ?: "",
                    phone = d.getString("phone") ?: "",
                    location = d.getString("location") ?: "",
                    photoBase64 = d.getString("photoBase64") ?: ""
                )
                onDone()
            }
            .addOnFailureListener { onDone() }
    }

    fun login(email: String, password: String, onResult: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                AnimalRepository.startListening()
                WorkerRepository.startListening()
                loadProfile { onResult(null) }
            }
            .addOnFailureListener { onResult(message(it)) }
    }

    fun register(name: String, email: String, password: String, role: String, onResult: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener onResult("No se pudo crear la cuenta")
                val data = mapOf("name" to name, "email" to email, "role" to role, "phone" to "", "location" to "", "photoBase64" to "")
                currentUser = User(uid, name, email, role)
                AnimalRepository.startListening()
                WorkerRepository.startListening()
                userDoc(uid).set(data)
                    .addOnSuccessListener { onResult(null) }
                    .addOnFailureListener { onResult(message(it)) }
            }
            .addOnFailureListener { onResult(message(it)) }
    }

    /** Firebase envía un correo con un enlace para crear una contraseña nueva. */
    fun sendPasswordReset(email: String, onResult: (String?) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(message(it)) }
    }

    /**
     * Cerrar sesión. Si la huella o el PIN están activados, la sesión de Firebase se conserva
     * "bloqueada": para volver a entrar se usa la huella o el PIN desde el Login.
     * Si no hay ninguno activado, se cierra la sesión por completo.
     */
    fun logout() {
        RatingRepository.stopListening()
        AnimalRepository.stopListening()
        WorkerRepository.stopListening()
        if (!biometricEnabled && pin == null) auth.signOut()
        currentUser = null
    }

    fun updateProfile(
        name: String,
        phone: String,
        location: String,
        photoBase64: String? = null,
        onResult: (String?) -> Unit
    ) {
        val cu = currentUser ?: return onResult("No hay sesión activa")
        val nextPhoto = photoBase64 ?: cu.photoBase64
        val data = mutableMapOf<String, Any>(
            "name" to name,
            "phone" to phone,
            "location" to location,
            "email" to cu.email
        )
        if (photoBase64 != null) data["photoBase64"] = photoBase64
        userDoc(cu.id)
            .set(data, SetOptions.merge())
            .addOnSuccessListener {
                currentUser = cu.copy(name = name, phone = phone, location = location, photoBase64 = nextPhoto)
                onResult(null)
            }
            .addOnFailureListener { onResult(message(it)) }
    }

    /** Para cambiar la contraseña, Firebase pide confirmar la actual. */
    fun changePassword(current: String, new: String, onResult: (String?) -> Unit) {
        val fu = auth.currentUser ?: return onResult("No hay sesión activa")
        val email = fu.email ?: return onResult("No hay sesión activa")
        if (new.length < MIN_PASSWORD) return onResult("La nueva contraseña debe tener mínimo $MIN_PASSWORD caracteres")
        fu.reauthenticate(EmailAuthProvider.getCredential(email, current))
            .addOnSuccessListener {
                fu.updatePassword(new)
                    .addOnSuccessListener { onResult(null) }
                    .addOnFailureListener { onResult(message(it)) }
            }
            .addOnFailureListener { onResult("La contraseña actual es incorrecta") }
    }

    /** Convierte los errores de Firebase en mensajes claros en español. */
    private fun message(e: Exception): String = when (e) {
        is FirebaseNetworkException -> "Sin conexión a internet. Inténtalo de nuevo."
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil"
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado"
        is FirebaseAuthInvalidUserException -> "No encontramos ese correo"
        is FirebaseAuthInvalidCredentialsException ->
            if (e.errorCode == "ERROR_INVALID_EMAIL") "Escribe un correo válido" else "Correo o contraseña incorrectos"
        else -> "Ocurrió un error"
    }
}
