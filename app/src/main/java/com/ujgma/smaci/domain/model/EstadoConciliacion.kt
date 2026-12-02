package com.ujgma.smaci.domain.model

/**
 * Estado general de conciliación de un punto de control tras comparar el inventario
 * esperado contra las detecciones confirmadas en vivo.
 */
enum class EstadoConciliacion {
    /** Todos los ítems esperados están presentes y cumplen con la cantidad requerida. */
    COMPLETO,

    /** Se detectó al menos un ítem esperado, pero faltan elementos por completar la cantidad. */
    PARCIAL,

    /** Ninguno de los ítems esperados fue detectado en el punto de control. */
    AUSENTE
}
