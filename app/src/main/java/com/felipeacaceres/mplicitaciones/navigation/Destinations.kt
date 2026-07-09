package com.felipeacaceres.mplicitaciones.navigation

sealed class Destinations(val route: String) {
    data object Buscar : Destinations("buscar")
    data object Resultados : Destinations("resultados")
    data object Detalle : Destinations("detalle/{codigo}") {
        fun crearRuta(codigo: String) = "detalle/${java.net.URLEncoder.encode(codigo, "UTF-8")}"
    }
    data object Analisis : Destinations("analisis")
    data object Favoritos : Destinations("favoritos")
    data object Ajustes : Destinations("ajustes")
}
