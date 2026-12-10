package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "ROLE_USER",
    val bio: String? = null,
    @Json(name = "favorite_roast") val favoriteRoast: String? = null,
    @Json(name = "phone_number") val phoneNumber: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class CoffeeBean(
    val id: Int = 0,
    @Json(name = "user_id") val userId: Int = 0,
    @Json(name = "bean_name") val beanName: String = "",
    val origin: String = "",
    @Json(name = "roast_level") val roastLevel: String = "",
    @Json(name = "process_type") val processType: String = "",
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class BrewMethod(
    val id: Int = 0,
    @Json(name = "user_id") val userId: Int = 0,
    @Json(name = "method_name") val methodName: String = "",
    @Json(name = "default_ratio") val defaultRatio: String = "1:15",
    @Json(name = "grind_size") val grindSize: String = "Medium-Fine",
    val instructions: String = "",
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class BrewLog(
    val id: Int = 0,
    @Json(name = "user_id") val userId: Int = 0,
    @Json(name = "coffee_bean_id") val coffeeBeanId: Int? = null,
    @Json(name = "brew_method_id") val brewMethodId: Int? = null,
    @Json(name = "coffee_weight_grams") val coffeeWeightGrams: Double = 0.0,
    @Json(name = "water_volume_ml") val waterVolumeMl: Double = 0.0,
    @Json(name = "water_temp_celsius") val waterTempCelsius: Double = 93.0,
    val rating: Int = 5,
    @Json(name = "flavor_notes") val flavorNotes: String = "",
    @Json(name = "brewed_at") val brewedAt: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null,
    // Optional joined relations from Sequelize include
    @Json(name = "CoffeeBean") val coffeeBean: CoffeeBean? = null,
    @Json(name = "BrewMethod") val brewMethod: BrewMethod? = null,
    @Json(name = "coffee_bean") val coffeeBeanLower: CoffeeBean? = null,
    @Json(name = "brew_method") val brewMethodLower: BrewMethod? = null,
    @Json(name = "bean_name") val beanNameFallback: String? = null,
    @Json(name = "method_name") val methodNameFallback: String? = null
) {
    fun resolvedBeanName(): String =
        coffeeBean?.beanName ?: coffeeBeanLower?.beanName ?: beanNameFallback ?: "Biji Kopi Tidak Tersedia"

    fun resolvedMethodName(): String =
        brewMethod?.methodName ?: brewMethodLower?.methodName ?: methodNameFallback ?: "Metode V60"
}

// Request Payloads
@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val bio: String? = null,
    @Json(name = "favorite_roast") val favoriteRoast: String? = null,
    @Json(name = "phone_number") val phoneNumber: String? = null
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RefreshRequest(
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "refreshToken") val refreshTokenCamel: String = refreshToken
)

@JsonClass(generateAdapter = true)
data class UpdateProfileRequest(
    val name: String,
    val bio: String?,
    @Json(name = "favorite_roast") val favoriteRoast: String?,
    @Json(name = "phone_number") val phoneNumber: String?
)

@JsonClass(generateAdapter = true)
data class BeanRequest(
    @Json(name = "bean_name") val beanName: String,
    val origin: String,
    @Json(name = "roast_level") val roastLevel: String,
    @Json(name = "process_type") val processType: String
)

@JsonClass(generateAdapter = true)
data class MethodRequest(
    @Json(name = "method_name") val methodName: String,
    @Json(name = "default_ratio") val defaultRatio: String,
    @Json(name = "grind_size") val grindSize: String,
    val instructions: String
)

@JsonClass(generateAdapter = true)
data class CreateBrewLogRequest(
    @Json(name = "coffee_bean_id") val coffeeBeanId: Int?,
    @Json(name = "brew_method_id") val brewMethodId: Int?,
    @Json(name = "coffee_weight_grams") val coffeeWeightGrams: Double,
    @Json(name = "water_volume_ml") val waterVolumeMl: Double,
    @Json(name = "water_temp_celsius") val waterTempCelsius: Double,
    val rating: Int,
    @Json(name = "flavor_notes") val flavorNotes: String
)

@JsonClass(generateAdapter = true)
data class UpdateBrewLogRequest(
    val rating: Int,
    @Json(name = "flavor_notes") val flavorNotes: String
)

// [TAMBAHAN BARU] Model untuk menangkap Error Response dari Backend
// Sangat berguna untuk menangkap pesan "Email sudah terdaftar" atau "Nomor telepon sudah digunakan"
@JsonClass(generateAdapter = true)
data class ErrorResponse(
    val message: String = "Terjadi kesalahan",
    val errors: Map<String, String>? = null
)