package com.ujgma.smaci.domain.model

/**
 * Representa una caja delimitadora (Bounding Box) detectada por el modelo de visión.
 * Las coordenadas (xMin, yMin, xMax, yMax) pueden ser normalizadas [0.0, 1.0] o en píxeles.
 *
 * @property xMin Coordenada X mínima (borde izquierdo)
 * @property yMin Coordenada Y mínima (borde superior)
 * @property xMax Coordenada X máxima (borde derecho)
 * @property yMax Coordenada Y máxima (borde inferior)
 * @property etiqueta Categoría o clase detectada (ej. "EXT", "BIE", "OBSTACULO", etc.)
 * @property confianza Nivel de confianza del detector [0.0, 1.0]
 */
data class CajaDeteccion(
    val xMin: Float,
    val yMin: Float,
    val xMax: Float,
    val yMax: Float,
    val etiqueta: String,
    val confianza: Float
) {
    val ancho: Float
        get() = (xMax - xMin).coerceAtLeast(0f)

    val alto: Float
        get() = (yMax - yMin).coerceAtLeast(0f)

    val area: Float
        get() = ancho * alto

    val centroX: Float
        get() = xMin + ancho / 2f

    val centroY: Float
        get() = yMin + alto / 2f
}
