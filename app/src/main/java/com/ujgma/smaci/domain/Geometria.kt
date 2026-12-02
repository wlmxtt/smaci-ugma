package com.ujgma.smaci.domain

import com.ujgma.smaci.domain.model.CajaDeteccion
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Utilidades de cálculo geométrico y espacial de cajas delimitadoras en Kotlin puro.
 */
object Geometria {

    /**
     * Calcula la métrica Intersection over Union (IoU) entre dos cajas delimitadoras.
     */
    fun calcularIoU(cajaA: CajaDeteccion, cajaB: CajaDeteccion): Float {
        val xInterMin = max(cajaA.xMin, cajaB.xMin)
        val yInterMin = max(cajaA.yMin, cajaB.yMin)
        val xInterMax = min(cajaA.xMax, cajaB.xMax)
        val yInterMax = min(cajaA.yMax, cajaB.yMax)

        val anchoInter = (xInterMax - xInterMin).coerceAtLeast(0f)
        val altoInter = (yInterMax - yInterMin).coerceAtLeast(0f)
        val areaInter = anchoInter * altoInter

        if (areaInter <= 0f) return 0f

        val areaUnion = cajaA.area + cajaB.area - areaInter
        return if (areaUnion > 0f) areaInter / areaUnion else 0f
    }

    /**
     * Proyecta una zona de acceso o maniobra alrededor de la caja original aplicando
     * factores de expansión en los ejes horizontal y vertical.
     */
    fun proyectarZonaAcceso(
        caja: CajaDeteccion,
        factorExpansionX: Float = 0.2f,
        factorExpansionY: Float = 0.3f
    ): CajaDeteccion {
        val expansionX = caja.ancho * factorExpansionX
        val expansionY = caja.alto * factorExpansionY

        return CajaDeteccion(
            xMin = caja.xMin - expansionX,
            yMin = caja.yMin - expansionY,
            xMax = caja.xMax + expansionX,
            yMax = caja.yMax + expansionY,
            etiqueta = "ZONA_ACCESO_${caja.etiqueta}",
            confianza = caja.confianza
        )
    }

    /**
     * Calcula la proporción del área del equipo que resulta solapada u obstruida
     * por la presencia de una caja de obstáculo [0.0, 1.0].
     */
    fun calcularCobertura(equipo: CajaDeteccion, obstaculo: CajaDeteccion): Float {
        val xInterMin = max(equipo.xMin, obstaculo.xMin)
        val yInterMin = max(equipo.yMin, obstaculo.yMin)
        val xInterMax = min(equipo.xMax, obstaculo.xMax)
        val yInterMax = min(equipo.yMax, obstaculo.yMax)

        val anchoInter = (xInterMax - xInterMin).coerceAtLeast(0f)
        val altoInter = (yInterMax - yInterMin).coerceAtLeast(0f)
        val areaInter = anchoInter * altoInter

        val areaEquipo = equipo.area
        return if (areaEquipo > 0f) (areaInter / areaEquipo).coerceIn(0f, 1f) else 0f
    }

    /**
     * Calcula la distancia euclidiana entre los centros de dos cajas, normalizada por
     * la dimensión de referencia (ancho y alto de imagen o marco).
     */
    fun calcularDistanciaNormalizada(
        cajaA: CajaDeteccion,
        cajaB: CajaDeteccion,
        anchoReferencia: Float = 1.0f,
        altoReferencia: Float = 1.0f
    ): Float {
        val dx = (cajaA.centroX - cajaB.centroX) / anchoReferencia
        val dy = (cajaA.centroY - cajaB.centroY) / altoReferencia
        return hypot(dx, dy)
    }
}
