package com.felipeacaceres.mplicitaciones.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.felipeacaceres.mplicitaciones.ui.analysis.AnalysisScreen
import com.felipeacaceres.mplicitaciones.ui.analysis.AnalysisViewModel
import com.felipeacaceres.mplicitaciones.ui.common.AppContainer
import com.felipeacaceres.mplicitaciones.ui.detail.DetailScreen
import com.felipeacaceres.mplicitaciones.ui.detail.DetailViewModel
import com.felipeacaceres.mplicitaciones.ui.favorites.FavoritesScreen
import com.felipeacaceres.mplicitaciones.ui.favorites.FavoritesViewModel
import com.felipeacaceres.mplicitaciones.ui.results.ResultsScreen
import com.felipeacaceres.mplicitaciones.ui.results.ResultsViewModel
import com.felipeacaceres.mplicitaciones.ui.search.SearchScreen
import com.felipeacaceres.mplicitaciones.ui.search.SearchViewModel
import com.felipeacaceres.mplicitaciones.ui.settings.SettingsScreen
import com.felipeacaceres.mplicitaciones.ui.settings.SettingsViewModel
import java.net.URLDecoder

@Composable
fun MPNavHost(navController: NavHostController, container: AppContainer) {
    NavHost(navController = navController, startDestination = Destinations.Buscar.route) {
        composable(Destinations.Buscar.route) {
            val viewModel: SearchViewModel = viewModel(factory = viewModelFactory {
                initializer { SearchViewModel(container.repository, container.ticketPreferences, container.resultadosCompartidos) }
            })
            SearchScreen(
                viewModel = viewModel,
                onIrAResultados = { navController.navigate(Destinations.Resultados.route) }
            )
        }

        composable(Destinations.Resultados.route) {
            val viewModel: ResultsViewModel = viewModel(factory = viewModelFactory {
                initializer { ResultsViewModel(container.resultadosCompartidos, container.favoritesStore) }
            })
            ResultsScreen(
                viewModel = viewModel,
                onAbrirDetalle = { codigo -> navController.navigate(Destinations.Detalle.crearRuta(codigo)) }
            )
        }

        composable(
            route = Destinations.Detalle.route,
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { backStackEntry ->
            val codigoCodificado = backStackEntry.arguments?.getString("codigo").orEmpty()
            val codigo = URLDecoder.decode(codigoCodificado, "UTF-8")
            val viewModel: DetailViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    DetailViewModel(codigo, container.repository, container.ticketPreferences, container.favoritesStore)
                }
            })
            DetailScreen(viewModel = viewModel)
        }

        composable(Destinations.Analisis.route) {
            val viewModel: AnalysisViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    AnalysisViewModel(container.resultadosCompartidos, container.favoritesStore, container.fuenteAnalisis)
                }
            })
            AnalysisScreen(viewModel = viewModel)
        }

        composable(Destinations.Favoritos.route) {
            val viewModel: FavoritesViewModel = viewModel(factory = viewModelFactory {
                initializer { FavoritesViewModel(container.favoritesStore) }
            })
            FavoritesScreen(
                viewModel = viewModel,
                onAbrirDetalle = { codigo -> navController.navigate(Destinations.Detalle.crearRuta(codigo)) }
            )
        }

        composable(Destinations.Ajustes.route) {
            val viewModel: SettingsViewModel = viewModel(factory = viewModelFactory {
                initializer { SettingsViewModel(container.ticketPreferences) }
            })
            SettingsScreen(viewModel = viewModel)
        }
    }
}
