package com.example.data.repository

import com.example.data.local.SessionSnapshot
import com.example.data.local.TokenDataStore
import com.example.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import java.io.IOException

class AuthRepository(
    private val api: BrewRatioApiService,
    private val tokenDataStore: TokenDataStore,
    private val networkModule: NetworkModule
) {
    val sessionFlow: Flow<SessionSnapshot> = tokenDataStore.sessionFlow
    val sessionExpiredEvents: SharedFlow<Unit> = networkModule.sessionExpiredEvents

    suspend fun register(
        name: String,
        email: String,
        password: String,
        bio: String?,
        favoriteRoast: String?,
        phoneNumber: String?
    ): Result<String> {
        return try {
            val response = api.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                    bio = bio?.trim()?.takeIf { it.isNotEmpty() },
                    favoriteRoast = favoriteRoast?.trim()?.takeIf { it.isNotEmpty() },
                    phoneNumber = phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val (access, refresh) = JsonResponseParser.extractTokens(raw)
                val user = runCatching {
                    JsonResponseParser.parseObject<UserProfile>(networkModule.moshi, raw, "user")
                }.getOrNull()
                if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
                    tokenDataStore.saveAuthSession(
                        accessToken = access,
                        refreshToken = refresh,
                        userId = user?.id,
                        userName = user?.name ?: name.trim(),
                        userEmail = user?.email ?: email.trim(),
                        userRole = user?.role ?: "ROLE_USER"
                    )
                }
                Result.success("Registrasi berhasil! 3 metode V60 bawaan siap digunakan.")
            } else {
                val err = response.errorBody()?.string()
                // [UBAHAN] Menggunakan parseValidationError
                Result.failure(Exception(parseValidationError(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server backend. Pastikan Express.js berjalan."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserProfile?> {
        return try {
            val response = api.login(LoginRequest(email = email.trim(), password = password))
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val (access, refresh) = JsonResponseParser.extractTokens(raw)
                if (access.isNullOrBlank()) {
                    return Result.failure(Exception("Token akses tidak ditemukan pada respons server."))
                }
                val user = runCatching {
                    JsonResponseParser.parseObject<UserProfile>(networkModule.moshi, raw, "user")
                }.getOrNull()
                tokenDataStore.saveAuthSession(
                    accessToken = access,
                    refreshToken = refresh.orEmpty(),
                    userId = user?.id,
                    userName = user?.name,
                    userEmail = user?.email ?: email.trim(),
                    userRole = user?.role ?: "ROLE_USER"
                )
                Result.success(user)
            } else {
                val err = response.errorBody()?.string()
                // [UBAHAN] Menggunakan parseValidationError
                Result.failure(Exception(parseValidationError(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server backend. Pastikan Express.js berjalan."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(): Result<UserProfile> {
        return try {
            val response = api.getProfile()
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val user = JsonResponseParser.parseObject<UserProfile>(networkModule.moshi, raw, "user", "profile")
                    ?: return Result.failure(Exception("Gagal membaca profil pengguna."))
                tokenDataStore.updateUserInfo(
                    userName = user.name,
                    userEmail = user.email,
                    userRole = user.role.ifBlank { "ROLE_USER" }
                )
                Result.success(user)
            } else {
                val err = response.errorBody()?.string()
                // [UBAHAN] Menggunakan parseValidationError
                Result.failure(Exception(parseValidationError(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal memuat profil: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        name: String,
        bio: String?,
        favoriteRoast: String?,
        phoneNumber: String?
    ): Result<UserProfile> {
        return try {
            // REQ-4: Explicitly allow clearing optional fields back to null/empty
            val request = UpdateProfileRequest(
                name = name.trim(),
                bio = bio?.trim()?.takeIf { it.isNotEmpty() },
                favoriteRoast = favoriteRoast?.trim()?.takeIf { it.isNotEmpty() },
                phoneNumber = phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = api.updateProfile(request)
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val user = runCatching {
                    JsonResponseParser.parseObject<UserProfile>(networkModule.moshi, raw, "user", "profile")
                }.getOrNull() ?: UserProfile(
                    name = request.name,
                    email = tokenDataStore.getCurrentSnapshot().userEmail.orEmpty(),
                    role = "ROLE_USER",
                    bio = request.bio,
                    favoriteRoast = request.favoriteRoast,
                    phoneNumber = request.phoneNumber
                )
                tokenDataStore.updateUserInfo(
                    userName = user.name.ifBlank { request.name },
                    userEmail = user.email.ifBlank { tokenDataStore.getCurrentSnapshot().userEmail.orEmpty() },
                    userRole = user.role.ifBlank { "ROLE_USER" }
                )
                Result.success(user)
            } else {
                val err = response.errorBody()?.string()
                // [UBAHAN] Menggunakan parseValidationError
                Result.failure(Exception(parseValidationError(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal memperbarui profil: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val response = api.deleteProfile()
            if (response.isSuccessful) {
                tokenDataStore.clearSession()
                Result.success(Unit)
            } else {
                val err = response.errorBody()?.string()
                // [UBAHAN] Menggunakan parseValidationError
                Result.failure(Exception(parseValidationError(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menghapus akun: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        tokenDataStore.clearSession()
    }

    suspend fun updateServerUrl(url: String) {
        tokenDataStore.setBaseUrl(url)
    }

    // [TAMBAHAN BARU] Fungsi untuk membaca error response dari backend
    // Jika backend mengirim {"message": "Data sudah digunakan", "errors": {"email": "Email sudah terdaftar"}}
    // Fungsi ini akan mengambil pesan spesifik dari field error tersebut.
    private fun parseValidationError(errorBody: String?, code: Int): String {
        return try {
            val adapter = networkModule.moshi.adapter(ErrorResponse::class.java)
            val errorResponse = adapter.fromJson(errorBody ?: "")

            if (errorResponse?.errors != null && errorResponse.errors.isNotEmpty()) {
                // Menggabungkan semua pesan error spesifik (misal email dan phone error sekaligus)
                errorResponse.errors.values.joinToString("\n")
            } else {
                // Jika tidak ada field error spesifik, pakai pesan umum atau fallback ke parser lama
                errorResponse?.message ?: JsonResponseParser.extractErrorMessage(errorBody, code)
            }
        } catch (e: Exception) {
            // Jika parsing ErrorResponse gagal, kembalikan ke fungsi bawaan Anda sebelumnya
            JsonResponseParser.extractErrorMessage(errorBody, code)
        }
    }
}