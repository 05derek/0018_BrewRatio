package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface BrewRatioApiService {

    // 1. Auth & Profile
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponseBody>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<ResponseBody>

    @GET("api/users/profile")
    suspend fun getProfile(): Response<ResponseBody>

    @PUT("api/users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ResponseBody>

    @DELETE("api/users/profile")
    suspend fun deleteProfile(): Response<ResponseBody>

    // 2. CoffeeBeans (CRUDS)
    @GET("api/beans")
    suspend fun getBeans(@Query("q") keyword: String? = null): Response<ResponseBody>

    @POST("api/beans")
    suspend fun createBean(@Body request: BeanRequest): Response<ResponseBody>

    @PUT("api/beans/{id}")
    suspend fun updateBean(@Path("id") id: Int, @Body request: BeanRequest): Response<ResponseBody>

    @DELETE("api/beans/{id}")
    suspend fun deleteBean(@Path("id") id: Int): Response<ResponseBody>

    // 3. BrewMethods (CRUDS)
    @GET("api/methods")
    suspend fun getMethods(@Query("q") keyword: String? = null): Response<ResponseBody>

    @POST("api/methods")
    suspend fun createMethod(@Body request: MethodRequest): Response<ResponseBody>

    @PUT("api/methods/{id}")
    suspend fun updateMethod(@Path("id") id: Int, @Body request: MethodRequest): Response<ResponseBody>

    @DELETE("api/methods/{id}")
    suspend fun deleteMethod(@Path("id") id: Int): Response<ResponseBody>

    // 4. BrewLogs (CRUDS)
    @GET("api/brew-logs")
    suspend fun getBrewLogs(@Query("q") keyword: String? = null): Response<ResponseBody>

    @POST("api/brew-logs")
    suspend fun createBrewLog(@Body request: CreateBrewLogRequest): Response<ResponseBody>

    @PUT("api/brew-logs/{id}")
    suspend fun updateBrewLog(
        @Path("id") id: Int,
        @Body request: UpdateBrewLogRequest
    ): Response<ResponseBody>

    @DELETE("api/brew-logs/{id}")
    suspend fun deleteBrewLog(@Path("id") id: Int): Response<ResponseBody>
}