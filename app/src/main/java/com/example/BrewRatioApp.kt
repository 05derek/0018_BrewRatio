package com.example

import android.app.Application
import com.example.data.local.LocalFileStorageManager
import com.example.data.local.TokenDataStore
import com.example.data.remote.NetworkModule
import com.example.data.repository.AuthRepository
import com.example.data.repository.CoffeeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val tokenDataStore = TokenDataStore(application)
    val localFileManager = LocalFileStorageManager(application)
    val networkModule = NetworkModule(tokenDataStore)
    val authRepository = AuthRepository(networkModule.apiService, tokenDataStore, networkModule)
    val coffeeRepository = CoffeeRepository(networkModule.apiService, networkModule, localFileManager)
}

class BrewRatioApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.tokenDataStore.initializeCache()
        }
    }
}
