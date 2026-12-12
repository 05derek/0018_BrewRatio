package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "brewratio_session")

data class SessionSnapshot(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: Int? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val userRole: String = "Guest",
    val baseUrl: String = DEFAULT_BASE_URL
) {
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() && userRole == "ROLE_USER"

    companion object {
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"
    }
}

class TokenDataStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role")
        val BASE_URL = stringPreferencesKey("base_url")
    }

    @Volatile
    private var cachedSnapshot: SessionSnapshot = SessionSnapshot()

    val sessionFlow: Flow<SessionSnapshot> = context.dataStore.data.map { prefs ->
        val snap = SessionSnapshot(
            accessToken = prefs[Keys.ACCESS_TOKEN],
            refreshToken = prefs[Keys.REFRESH_TOKEN],
            userId = prefs[Keys.USER_ID],
            userName = prefs[Keys.USER_NAME],
            userEmail = prefs[Keys.USER_EMAIL],
            userRole = prefs[Keys.USER_ROLE] ?: "Guest",
            baseUrl = normalizeBaseUrl(prefs[Keys.BASE_URL] ?: SessionSnapshot.DEFAULT_BASE_URL)
        )
        cachedSnapshot = snap
        snap
    }

    suspend fun initializeCache() {
        cachedSnapshot = sessionFlow.first()
    }

    fun getCurrentSnapshot(): SessionSnapshot {
        if (cachedSnapshot.accessToken == null && cachedSnapshot.baseUrl == SessionSnapshot.DEFAULT_BASE_URL) {
            return runBlocking { sessionFlow.first() }
        }
        return cachedSnapshot
    }

    suspend fun saveAuthSession(
        accessToken: String,
        refreshToken: String,
        userId: Int?,
        userName: String?,
        userEmail: String?,
        userRole: String = "ROLE_USER"
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            if (userId != null) prefs[Keys.USER_ID] = userId else prefs.remove(Keys.USER_ID)
            if (userName != null) prefs[Keys.USER_NAME] = userName else prefs.remove(Keys.USER_NAME)
            if (userEmail != null) prefs[Keys.USER_EMAIL] = userEmail else prefs.remove(Keys.USER_EMAIL)
            prefs[Keys.USER_ROLE] = userRole
        }
        cachedSnapshot = cachedSnapshot.copy(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = userId,
            userName = userName,
            userEmail = userEmail,
            userRole = userRole
        )
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[Keys.REFRESH_TOKEN] = refreshToken
            }
        }
        cachedSnapshot = cachedSnapshot.copy(
            accessToken = accessToken,
            refreshToken = refreshToken?.takeIf { it.isNotBlank() } ?: cachedSnapshot.refreshToken
        )
    }

    suspend fun updateUserInfo(userName: String, userEmail: String, userRole: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_EMAIL] = userEmail
            prefs[Keys.USER_ROLE] = userRole
        }
        cachedSnapshot = cachedSnapshot.copy(
            userName = userName,
            userEmail = userEmail,
            userRole = userRole
        )
    }

    suspend fun setBaseUrl(rawUrl: String) {
        val normalized = normalizeBaseUrl(rawUrl)
        context.dataStore.edit { prefs ->
            prefs[Keys.BASE_URL] = normalized
        }
        cachedSnapshot = cachedSnapshot.copy(baseUrl = normalized)
    }

    suspend fun clearSession() {
        val preservedUrl = cachedSnapshot.baseUrl
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_NAME)
            prefs.remove(Keys.USER_EMAIL)
            prefs.remove(Keys.USER_ROLE)
        }
        cachedSnapshot = SessionSnapshot(baseUrl = preservedUrl)
    }

    companion object {
        fun normalizeBaseUrl(url: String): String {
            var cleaned = url.trim()
            if (cleaned.isEmpty()) return SessionSnapshot.DEFAULT_BASE_URL
            if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
                cleaned = "http://$cleaned"
            }
            if (!cleaned.endsWith("/")) {
                cleaned = "$cleaned/"
            }
            return cleaned
        }
    }
}
