package com.ujgma.smaci.domain

/**
 * Configuración central de umbrales y parámetros técnicos para algoritmos de visión,
 * análisis geométrico, votación temporal y verificación cromática.
 */
object Umbrales {

    /** Umbral mínimo de confianza para aceptar una detección del modelo (0.45 = 45%). */
    const val confDetector: Float = 0.45f

    /** Umbral de Intersection-over-Union (IoU) para la supresión de no máximos (NMS) (0.45 = 45%). */
    const val nmsIou: Float = 0.45f

    /** Número mínimo (k) de ocurrencias requeridas dentro de la ventana para confirmar detección. */
    const val votacionK: Int = 3

    /** Tamaño (N) de la ventana temporal deslizante medida en cantidad de frames procesados. */
    const val votacionN: Int = 5

    /** Porcentaje de cobertura u solapamiento mínimo sobre un equipo para considerarlo obstruido (15%). */
    const val obsCoberturaEquipo: Float = 0.15f

    /** Porcentaje de cobertura u solapamiento mínimo sobre una salida para considerarla obstruida (10%). */
    const val obsCoberturaSalida: Float = 0.10f

    /** Distancia euclidiana normalizada máxima entre centros para considerar interferencia de obstáculo (0.35). */
    const val obsDistanciaNorm: Float = 0.35f

    /** Valor mínimo de Saturación en espacio HSV [0-255] para detectar luz piloto activa. */
    const val luzHsvSMin: Int = 120

    /** Valor mínimo de Brillantez/Valor en espacio HSV [0-255] para detectar luz piloto activa. */
    const val luzHsvVMin: Int = 180

    /** Umbral mínimo de contraste (diferencia percentil 99 vs mediana en canal V) para luz piloto encendida. */
    const val luzContrasteP99Mediana: Double = 65.0

    /** Área mínima en píxeles que debe ocupar el haz de luz del piloto para evitar falsos positivos por ruido. */
    const val luzAreaMinPx: Int = 12
}
