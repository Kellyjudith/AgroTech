package com.tuapp.agrotech.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.tuapp.agrotech.ui.common.tr

/**
 * Valoraciones de la app en Cloud Firestore (colección "ratings"):
 *   stars (number 1-5), comment (string), userId, userEmail, createdAt (timestamp)
 */
object RatingRepository {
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
