package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.BrewRatioNavGraph
import com.example.ui.theme.BrewRatioTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.BrewViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        val appContainer = (application as BrewRatioApp).container

        setContent {
            BrewRatioTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(appContainer.authRepository)
                )
                val brewViewModel: BrewViewModel = viewModel(
                    factory = BrewViewModel.Factory(appContainer.coffeeRepository)
                )
                BrewRatioNavGraph(
                    authViewModel = authViewModel,
                    brewViewModel = brewViewModel
                )
            }
        }
    }
}
