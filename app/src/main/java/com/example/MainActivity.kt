package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.remote.CloudSyncClient
import com.example.data.repository.FinanceRepository
import com.example.ui.screens.MainDashboardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CtaSaoudiTheme
import com.example.ui.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = AppDatabase.getInstance(applicationContext)
        val repository = FinanceRepository(
            dao = database.financeDao(),
            cloudClient = CloudSyncClient()
        )
        val factory = FinanceViewModel.Factory(repository)

        setContent {
            CtaSaoudiTheme {
                val financeViewModel: FinanceViewModel = viewModel(factory = factory)
                val uiState by financeViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(uiState.showSplash) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (uiState.showSplash) {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                }

                Crossfade(
                    targetState = uiState.showSplash,
                    animationSpec = tween(durationMillis = 420),
                    label = "splashCrossfade"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(onFinished = financeViewModel::dismissSplash)
                    } else {
                        MainDashboardScreen(
                            uiState = uiState,
                            toastEvents = financeViewModel.toastEvents,
                            viewModel = financeViewModel
                        )
                    }
                }
            }
        }
    }
}
