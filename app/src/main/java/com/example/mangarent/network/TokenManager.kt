package com.example.mangarent.network

import android.content.Context
import android.content.SharedPreferences
import com.example.mangarent.model.User

// Menyimpan sesi JWT (Access Token, Refresh Token, dan data User) secara lokal
class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(accessToken: String, refreshToken: String, user: User) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAMA, user.nama)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_ROLE, user.role)
            .apply()
    }

    fun updateAccessToken(accessToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getUser(): User? {
        val id = prefs.getInt(KEY_USER_ID, -1)
        val nama = prefs.getString(KEY_USER_NAMA, null)
        val email = prefs.getString(KEY_USER_EMAIL, null)
        val role = prefs.getString(KEY_USER_ROLE, null)
        if (id == -1 || nama == null || email == null || role == null) return null
        return User(id = id, nama = nama, email = email, role = role)
    }

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && getUser() != null

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "mangarent_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAMA = "user_nama"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
    }
}
