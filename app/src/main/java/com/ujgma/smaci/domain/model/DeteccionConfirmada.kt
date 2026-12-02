package com.ujgma.smaci.domain.model

/**
 * Representa una detección que ha sido validada y confirmada a través
 * del mecanismo de votación temporal a lo largo de una ventana de frames.
 *
 * @property caja Caja delimitadora detectada
 * @property frameId Identificador o timestamp del frame donde se consolidó
 * @property aparicionesEnVentana Número de ocurrencias dentro de la ventana temporal N
 */
data class DeteccionConfirmada(
    val caja: CajaDeteccion,
    val frameId: Long,
    val aparicionesEnVentana: Int
)
