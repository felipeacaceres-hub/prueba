package com.felipeacaceres.mplicitaciones.data.model

import kotlinx.serialization.Serializable

/**
 * Modelos de datos para la API pública de Mercado Público
 * (http://api.mercadopublico.cl/servicios/v1/publico/licitaciones.json).
 *
 * Todos los campos son opcionales con valores por defecto porque el detalle
 * devuelto varía según se consulte por fecha/estado (resumido) o por código
 * (completo), y porque el organismo no documenta un contrato JSON estricto.
 */

@Serializable
data class LicitacionesResponse(
    val Cantidad: Int = 0,
    val FechaCreacion: String? = null,
    val Listado: List<Licitacion> = emptyList()
)

@Serializable
data class Licitacion(
    val CodigoExterno: String = "",
    val Nombre: String? = null,
    val NombreOrganismo: String? = null,
    val CodigoEstado: Int? = null,
    val Estado: String? = null,
    val Descripcion: String? = null,
    val Tipo: String? = null,
    val TipoConvocatoria: String? = null,
    val Region: String? = null,
    val FechaCreacion: String? = null,
    val FechaCierre: String? = null,
    val FechaPublicacion: String? = null,
    val MontoEstimado: Double? = null,
    val Moneda: String? = null,
    val Comprador: Comprador? = null,
    val Fechas: Fechas? = null,
    val Items: ItemsWrapper? = null,
    val Adjudicacion: Adjudicacion? = null
) {
    val nombreOrganismoEfectivo: String?
        get() = Comprador?.NombreOrganismo ?: NombreOrganismo

    val fechaCierreEfectiva: String?
        get() = Fechas?.FechaCierre ?: FechaCierre

    val montoEstimadoEfectivo: Double?
        get() = MontoEstimado ?: Adjudicacion?.MontoTotalAdjudicacion
}

@Serializable
data class Comprador(
    val NombreOrganismo: String? = null,
    val RutUnidad: String? = null,
    val CodigoUnidad: String? = null,
    val NombreUnidad: String? = null,
    val RutUsuario: String? = null,
    val NombreUsuario: String? = null
)

@Serializable
data class Fechas(
    val FechaCreacion: String? = null,
    val FechaPublicacion: String? = null,
    val FechaInicio: String? = null,
    val FechaFinal: String? = null,
    val FechaCierre: String? = null,
    val FechaAdjudicacion: String? = null,
    val FechaEstimadaAdjudicacion: String? = null
)

@Serializable
data class ItemsWrapper(
    val Cantidad: Int? = null,
    val Listado: List<ItemLicitacion> = emptyList()
)

@Serializable
data class ItemLicitacion(
    val Correlativo: Int? = null,
    val CodigoProducto: String? = null,
    val NombreProducto: String? = null,
    val Descripcion: String? = null,
    val Cantidad: Double? = null,
    val UnidadMedida: String? = null,
    val MontoUnitarioEstimado: Double? = null
)

@Serializable
data class Adjudicacion(
    val FechaNotificacion: String? = null,
    val MontoTotalAdjudicacion: Double? = null
)

/** Estados soportados por el parámetro `estado` del servicio público. */
enum class EstadoLicitacion(val valorApi: String, val etiqueta: String) {
    TODOS("todos", "Todos"),
    ACTIVAS("activas", "Activas (recibiendo ofertas)"),
    PUBLICADA("publicada", "Publicada"),
    CERRADA("cerrada", "Cerrada"),
    DESIERTA("desierta", "Desierta"),
    ADJUDICADA("adjudicada", "Adjudicada"),
    REVOCADA("revocada", "Revocada"),
    SUSPENDIDA("suspendida", "Suspendida")
}
