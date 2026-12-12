package com.example.data.remote

import com.example.data.local.TokenDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class NetworkModule(private val tokenDataStore: TokenDataStore) {

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val dynamicBaseUrlInterceptor = Interceptor { chain ->
        val original = chain.request()
        val configuredUrl = tokenDataStore.getCurrentSnapshot().baseUrl.toHttpUrlOrNull()
        val newRequest = if (configuredUrl != null) {
            val updatedUrl = original.url.newBuilder()
                .scheme(configuredUrl.scheme)
                .host(configuredUrl.host)
                .port(configuredUrl.port)
                .build()
            original.newBuilder().url(updatedUrl).build()
        } else {
            original
        }
        chain.proceed(newRequest)
    }

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request()
        val path = request.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        if (isPublicAuth) {
            return@Interceptor chain.proceed(request)
        }

        val token = tokenDataStore.getCurrentSnapshot().accessToken
        val authorizedRequest = if (!token.isNullOrBlank()) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }
        chain.proceed(authorizedRequest)
    }

    private val tokenAuthenticator = Authenticator { _, response ->
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return@Authenticator null
        }

        if (responseCount(response) >= 2) {
            runBlocking { tokenDataStore.clearSession() }
            _sessionExpiredEvents.tryEmit(Unit)
            return@Authenticator null
        }

        val refreshToken = tokenDataStore.getCurrentSnapshot().refreshToken
        if (refreshToken.isNullOrBlank()) {
            runBlocking { tokenDataStore.clearSession() }
            _sessionExpiredEvents.tryEmit(Unit)
            return@Authenticator null
        }

        synchronized(this) {
            val latestToken = tokenDataStore.getCurrentSnapshot().accessToken
            val reqAuthHeader = response.request.header("Authorization")
            if (!latestToken.isNullOrBlank() && reqAuthHeader != "Bearer $latestToken") {
                return@Authenticator response.request.newBuilder()
                    .header("Authorization", "Bearer $latestToken")
                    .build()
            }

            val baseUrl = tokenDataStore.getCurrentSnapshot().baseUrl
            val refreshUrl = "${baseUrl.trimEnd('/')}/api/auth/refresh"
            val payload = JSONObject().apply {
                put("refresh_token", refreshToken)
                put("refreshToken", refreshToken)
            }.toString()

            val refreshClient = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val refreshReq = Request.Builder()
                .url(refreshUrl)
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val refreshResp = runCatching { refreshClient.newCall(refreshReq).execute() }.getOrNull()
            if (refreshResp == null || !refreshResp.isSuccessful) {
                refreshResp?.close()
                runBlocking { tokenDataStore.clearSession() }
                _sessionExpiredEvents.tryEmit(Unit)
                return@Authenticator null
            }

            val bodyStr = refreshResp.body?.string().orEmpty()
            refreshResp.close()

            val (newAccess, newRefresh) = JsonResponseParser.extractTokens(bodyStr)
            if (newAccess.isNullOrBlank()) {
                runBlocking { tokenDataStore.clearSession() }
                _sessionExpiredEvents.tryEmit(Unit)
                return@Authenticator null
            }

            runBlocking { tokenDataStore.updateTokens(newAccess, newRefresh) }
            response.request.newBuilder()
                .header("Authorization", "Bearer $newAccess")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(dynamicBaseUrlInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .authenticator(tokenAuthenticator)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    val apiService: BrewRatioApiService = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3000/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(BrewRatioApiService::class.java)
}

object JsonResponseParser {

    private val anyMoshi: Moshi = Moshi.Builder().build()
    private val mapAdapter = anyMoshi.adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )
    private val anyAdapter = anyMoshi.adapter<Any>(Any::class.java)

    @Suppress("UNCHECKED_CAST")
    fun extractErrorMessage(errorBody: String?, code: Int): String {
        if (!errorBody.isNullOrBlank()) {
            runCatching {
                val obj = mapAdapter.fromJson(errorBody)
                val msg = (obj?.get("message") as? String)
                    ?.takeIf { it.isNotBlank() }
                    ?: (obj?.get("error") as? String)?.takeIf { it.isNotBlank() }
                    ?: (obj?.get("msg") as? String)?.takeIf { it.isNotBlank() }
                if (!msg.isNullOrBlank()) return msg
            }
        }
        return when (code) {
            400 -> "Input tidak valid. Periksa kembali data Anda."
            401 -> "Sesi berakhir atau email/kata sandi salah."
            403 -> "Anda tidak memiliki izin akses."
            404 -> "Data tidak ditemukan."
            409 -> "Email sudah terdaftar."
            else -> "Terjadi kesalahan server ($code)."
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun extractTokens(rawJson: String): Pair<String?, String?> {
        return runCatching {
            val root = mapAdapter.fromJson(rawJson) ?: return null to null
            val data = (root["data"] as? Map<String, Any?>) ?: root
            val access = (data["access_token"] as? String)?.takeIf { it.isNotBlank() }
                ?: (data["accessToken"] as? String)?.takeIf { it.isNotBlank() }
                ?: (data["token"] as? String)?.takeIf { it.isNotBlank() }
            val refresh = (data["refresh_token"] as? String)?.takeIf { it.isNotBlank() }
                ?: (data["refreshToken"] as? String)?.takeIf { it.isNotBlank() }
            access to refresh
        }.getOrDefault(null to null)
    }

    @Suppress("UNCHECKED_CAST")
    fun extractObjectJson(rawJson: String, vararg candidateKeys: String): String {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("{")) return trimmed
        val root = mapAdapter.fromJson(trimmed) ?: return trimmed
        for (key in candidateKeys) {
            (root[key] as? Map<String, Any?>)?.let { return anyAdapter.toJson(it) }
        }
        (root["data"] as? Map<String, Any?>)?.let { dataObj ->
            for (key in candidateKeys) {
                (dataObj[key] as? Map<String, Any?>)?.let { return anyAdapter.toJson(it) }
            }
            return anyAdapter.toJson(dataObj)
        }
        return trimmed
    }

    @Suppress("UNCHECKED_CAST")
    fun extractArrayJson(rawJson: String, vararg candidateKeys: String): String {
        val trimmed = rawJson.trim()
        if (trimmed.startsWith("[")) return trimmed
        if (!trimmed.startsWith("{")) return "[]"
        val root = mapAdapter.fromJson(trimmed) ?: return "[]"
        for (key in candidateKeys) {
            (root[key] as? List<Any?>)?.let { return anyAdapter.toJson(it) }
        }
        when (val dataVal = root["data"]) {
            is List<*> -> return anyAdapter.toJson(dataVal)
            is Map<*, *> -> {
                for (key in candidateKeys) {
                    (dataVal[key] as? List<Any?>)?.let { return anyAdapter.toJson(it) }
                }
            }
        }
        return "[]"
    }

    inline fun <reified T> parseObject(moshi: Moshi, rawJson: String, vararg candidateKeys: String): T? {
        val objJson = extractObjectJson(rawJson, *candidateKeys)
        return moshi.adapter(T::class.java).fromJson(objJson)
    }

    inline fun <reified T> parseList(moshi: Moshi, rawJson: String, vararg candidateKeys: String): List<T> {
        val arrJson = extractArrayJson(rawJson, *candidateKeys)
        val type = Types.newParameterizedType(List::class.java, T::class.java)
        return moshi.adapter<List<T>>(type).fromJson(arrJson).orEmpty()
    }
}
