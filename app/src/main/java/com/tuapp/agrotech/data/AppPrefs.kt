package com.tuapp.agrotech.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Preferencias guardadas en el teléfono (sobreviven al cerrar la app):
 * idioma, tema, huella activada, PIN (guardado como hash) y si ya se vio el onboarding.
 * Se inicializa una sola vez en MainActivity.
 */
object AppPrefs {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("agrotech_prefs", Context.MODE_PRIVATE)
        }
    }

    fun getString(key: String, default: String? = null): String? = prefs?.getString(key, default) ?: default
    fun getBoolean(key: String, default: Boolean = false): Boolean = prefs?.getBoolean(key, default) ?: default

    fun putString(key: String, value: String?) {
        prefs?.edit()?.apply { if (value == null) remove(key) else putString(key, value) }?.apply()
    }

    fun putBoolean(key: String, value: Boolean) {
        prefs?.edit()?.putBoolean(key, value)?.apply()
    }
}
