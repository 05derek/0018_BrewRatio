package com.example.data.repository

import com.example.data.local.LocalFileStorageManager
import com.example.data.local.LocalLogFile
import com.example.data.remote.*
import java.io.IOException

class CoffeeRepository(
    private val api: BrewRatioApiService,
    private val networkModule: NetworkModule,
    private val localFileManager: LocalFileStorageManager
) {

    // --- CoffeeBeans (CRUDS) ---
    suspend fun getBeans(query: String? = null): Result<List<CoffeeBean>> {
        return try {
            val q = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getBeans(q)
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val beans = JsonResponseParser.parseList<CoffeeBean>(
                    networkModule.moshi, raw, "beans", "coffeeBeans", "items"
                )
                Result.success(beans)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat memuat biji kopi. Periksa koneksi server backend."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createBean(
        beanName: String,
        origin: String,
        roastLevel: String,
        processType: String
    ): Result<CoffeeBean> {
        return try {
            val response = api.createBean(
                BeanRequest(beanName.trim(), origin.trim(), roastLevel.trim(), processType.trim())
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val bean = runCatching {
                    JsonResponseParser.parseObject<CoffeeBean>(networkModule.moshi, raw, "bean", "coffeeBean")
                }.getOrNull() ?: CoffeeBean(
                    beanName = beanName.trim(),
                    origin = origin.trim(),
                    roastLevel = roastLevel.trim(),
                    processType = processType.trim()
                )
                Result.success(bean)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menyimpan biji kopi: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBean(
        id: Int,
        beanName: String,
        origin: String,
        roastLevel: String,
        processType: String
    ): Result<CoffeeBean> {
        return try {
            val response = api.updateBean(
                id,
                BeanRequest(beanName.trim(), origin.trim(), roastLevel.trim(), processType.trim())
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val bean = runCatching {
                    JsonResponseParser.parseObject<CoffeeBean>(networkModule.moshi, raw, "bean", "coffeeBean")
                }.getOrNull() ?: CoffeeBean(
                    id = id,
                    beanName = beanName.trim(),
                    origin = origin.trim(),
                    roastLevel = roastLevel.trim(),
                    processType = processType.trim()
                )
                Result.success(bean)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal memperbarui biji kopi: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBean(id: Int): Result<Unit> {
        return try {
            val response = api.deleteBean(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menghapus biji kopi: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- BrewMethods (CRUDS) ---
    suspend fun getMethods(query: String? = null): Result<List<BrewMethod>> {
        return try {
            val q = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getMethods(q)
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val methods = JsonResponseParser.parseList<BrewMethod>(
                    networkModule.moshi, raw, "methods", "brewMethods", "items"
                )
                Result.success(methods)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat memuat metode seduh. Periksa koneksi server backend."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createMethod(
        methodName: String,
        defaultRatio: String,
        grindSize: String,
        instructions: String
    ): Result<BrewMethod> {
        return try {
            val response = api.createMethod(
                MethodRequest(methodName.trim(), defaultRatio.trim(), grindSize.trim(), instructions.trim())
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val method = runCatching {
                    JsonResponseParser.parseObject<BrewMethod>(networkModule.moshi, raw, "method", "brewMethod")
                }.getOrNull() ?: BrewMethod(
                    methodName = methodName.trim(),
                    defaultRatio = defaultRatio.trim(),
                    grindSize = grindSize.trim(),
                    instructions = instructions.trim()
                )
                Result.success(method)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menambah metode seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMethod(
        id: Int,
        methodName: String,
        defaultRatio: String,
        grindSize: String,
        instructions: String
    ): Result<BrewMethod> {
        return try {
            val response = api.updateMethod(
                id,
                MethodRequest(methodName.trim(), defaultRatio.trim(), grindSize.trim(), instructions.trim())
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val method = runCatching {
                    JsonResponseParser.parseObject<BrewMethod>(networkModule.moshi, raw, "method", "brewMethod")
                }.getOrNull() ?: BrewMethod(
                    id = id,
                    methodName = methodName.trim(),
                    defaultRatio = defaultRatio.trim(),
                    grindSize = grindSize.trim(),
                    instructions = instructions.trim()
                )
                Result.success(method)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal memperbarui metode seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMethod(id: Int): Result<Unit> {
        return try {
            val response = api.deleteMethod(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menghapus metode seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- BrewLogs (CRUDS) ---
    suspend fun getBrewLogs(query: String? = null): Result<List<BrewLog>> {
        return try {
            val q = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getBrewLogs(q)
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val logs = JsonResponseParser.parseList<BrewLog>(
                    networkModule.moshi, raw, "brewLogs", "brew_logs", "logs", "items"
                )
                Result.success(logs)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat memuat logbook seduh. Periksa koneksi server backend."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createBrewLog(
        coffeeBeanId: Int?,
        brewMethodId: Int?,
        coffeeWeightGrams: Double,
        waterVolumeMl: Double,
        waterTempCelsius: Double,
        rating: Int,
        flavorNotes: String
    ): Result<BrewLog> {
        return try {
            val response = api.createBrewLog(
                CreateBrewLogRequest(
                    coffeeBeanId = coffeeBeanId,
                    brewMethodId = brewMethodId,
                    coffeeWeightGrams = coffeeWeightGrams,
                    waterVolumeMl = waterVolumeMl,
                    waterTempCelsius = waterTempCelsius,
                    rating = rating,
                    flavorNotes = flavorNotes.trim()
                )
            )
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val created = runCatching {
                    JsonResponseParser.parseObject<BrewLog>(networkModule.moshi, raw, "brewLog", "brew_log", "log")
                }.getOrNull() ?: BrewLog(
                    coffeeBeanId = coffeeBeanId,
                    brewMethodId = brewMethodId,
                    coffeeWeightGrams = coffeeWeightGrams,
                    waterVolumeMl = waterVolumeMl,
                    waterTempCelsius = waterTempCelsius,
                    rating = rating,
                    flavorNotes = flavorNotes.trim()
                )
                Result.success(created)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menyimpan log seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBrewLog(id: Int, rating: Int, flavorNotes: String): Result<BrewLog> {
        return try {
            val response = api.updateBrewLog(id, UpdateBrewLogRequest(rating, flavorNotes.trim()))
            if (response.isSuccessful) {
                val raw = response.body()?.string().orEmpty()
                val updated = runCatching {
                    JsonResponseParser.parseObject<BrewLog>(networkModule.moshi, raw, "brewLog", "brew_log", "log")
                }.getOrNull() ?: BrewLog(id = id, rating = rating, flavorNotes = flavorNotes.trim())
                Result.success(updated)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal memperbarui log seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBrewLog(id: Int): Result<Unit> {
        return try {
            val response = api.deleteBrewLog(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val err = response.errorBody()?.string()
                Result.failure(Exception(JsonResponseParser.extractErrorMessage(err, response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal menghapus log seduh: koneksi server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Local File Storage (.txt) (CRUDS) ---
    suspend fun listLocalFiles(query: String = ""): List<LocalLogFile> =
        localFileManager.listFiles(query)

    suspend fun exportLocalTextFile(fileName: String, content: String): Result<LocalLogFile> =
        localFileManager.exportTextFile(fileName, content)

    suspend fun updateLocalTextFile(fileName: String, content: String): Result<LocalLogFile> =
        localFileManager.updateFile(fileName, content)

    suspend fun deleteLocalTextFile(fileName: String): Result<Unit> =
        localFileManager.deleteFile(fileName)
}
