package com.felipeacaceres.mplicitaciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.felipeacaceres.mplicitaciones.navigation.MPNavHost
import com.felipeacaceres.mplicitaciones.navigation.MPBottomBar
import com.felipeacaceres.mplicitaciones.ui.common.AppContainer
import com.felipeacaceres.mplicitaciones.ui.theme.LicitacionesMPTheme
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MPApplication).container
        setContent {
            LicitacionesMPTheme {
                MPApp(container)
            }
        }
    }
}

@Composable
private fun MPApp(container: AppContainer) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { MPBottomBar(navController) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            MPNavHost(navController = navController, container = container)
        }
    }
}
