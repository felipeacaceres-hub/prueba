package com.felipeacaceres.mplicitaciones.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

private data class ItemBarra(val destino: Destinations, val etiqueta: String, val icono: androidx.compose.ui.graphics.vector.ImageVector)

private val items = listOf(
    ItemBarra(Destinations.Buscar, "Buscar", Icons.Filled.Search),
    ItemBarra(Destinations.Favoritos, "Favoritos", Icons.Filled.Star),
    ItemBarra(Destinations.Analisis, "Análisis", Icons.Filled.BarChart),
    ItemBarra(Destinations.Ajustes, "Ajustes", Icons.Filled.Settings)
)

@Composable
fun MPBottomBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.destino.route,
                onClick = {
                    navController.navigate(item.destino.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                label = { Text(item.etiqueta) }
            )
        }
    }
}
