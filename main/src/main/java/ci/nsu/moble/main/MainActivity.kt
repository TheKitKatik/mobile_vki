package ci.nsu.moble.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ci.nsu.moble.main.data.network.TokenManager
import ci.nsu.moble.main.ui.navigation.NavGraph
import ci.nsu.moble.main.ui.navigation.Routes
import ci.nsu.moble.main.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            AppTheme {
                // Если токен уже есть — сразу на главный экран
                val startDestination = if (TokenManager.token != null) {
                    Routes.HOME
                } else {
                    Routes.LOGIN
                }

                NavGraph(startDestination = startDestination)
            }
        }
    }
}