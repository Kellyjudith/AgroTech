package com.tuapp.agrotech.data

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tuapp.agrotech.ui.common.tr

/**
 * Valoraciones de la app en Cloud Firestore (colección "ratings"):
 *   stars (number 1-5), comment (string), userId, userEmail, createdAt (timestamp)
 */
object RatingRepository {
    data class AppRating(val stars: Int)

    val ratings = mutableStateListOf<AppRating>()
    private var listener: ListenerRegistration? = null

    fun startListening() {
        if (listener != null) return
        listener = FirebaseFirestore.getInstance().collection("ratings")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.w("RatingRepository", "Error al escuchar valoraciones", e)
                    listener?.remove()
                    listener = null
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                ratings.clear()
                val list = snapshot.documents.mapNotNull { doc ->
                    val s = doc.getLong("stars")?.toInt()
                    if (s != null) AppRating(s) else null
                }
                ratings.addAll(list)
            }
    }

    fun stopListening() {
        listener?.remove()
        listener = null
        ratings.clear()
    }

    val count: Int get() = ratings.size

    val average: Double
        get() = if (ratings.isEmpty()) 0.0 else ratings.map { it.stars }.average()

    fun countFor(stars: Int): Int = ratings.count { it.stars == stars }

    fun send(stars: Int, comment: String, onResult: (String?) -> Unit) {
        val user = AuthRepository.currentUser
        FirebaseFirestore.getInstance().collection("ratings").add(
            mapOf(
                "stars" to stars,
                "comment" to comment,
                "userId" to (user?.id ?: ""),
                "userEmail" to (user?.email ?: ""),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(tr("No se pudo enviar la valoración") + ": " + it.localizedMessage) }
        // Sin internet Firestore la guarda y la sube después; no hace falta esperar la respuesta
        if (SettingsRepository.offlineMode) onResult(null)
    }
}
