package com.ujgma.smaci.domain.model

/**
 * Resultado de la evaluación del algoritmo de obstrucción espacial sobre un equipo.
 *
 * @property estaObstruido Indica si el equipo o salida sobrepasa los umbrales de obstrucción
 * @property porcentajeCobertura Porcentaje del área del equipo superpuesta por el obstáculo [0.0, 1.0]
 * @property distanciaNormalizada Distancia euclidiana normalizada entre centros del equipo y obstáculo
 * @property obstaculo Caja del elemento obstaculizador identificado (si existe)
 * @property detalle Explicación del resultado normativo
 */
data class ResultadoObstruccion(
    val estaObstruido: Boolean,
    val porcentajeCobertura: Float,
    val distanciaNormalizada: Float,
    val obstaculo: CajaDeteccion? = null,
    val detalle: String = ""
)
