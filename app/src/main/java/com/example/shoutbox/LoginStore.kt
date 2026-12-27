package com.example.shoutbox

import android.content.Context

// Zapis i odczyt loginu w SharedPreferences (pary klucz–wartość, jak w konspekcie 7).
// "Pierwsze uruchomienie" = brak wartości pod kluczem "login" – bez dodatkowej flagi.
class LoginStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLogin(): String? = prefs.getString(KEY_LOGIN, null)

    fun saveLogin(login: String) {
        prefs.edit().putString(KEY_LOGIN, login).apply()
    }

    companion object {
        private const val PREFS_NAME = "shoutbox_prefs"
        private const val KEY_LOGIN = "login"
    }
}