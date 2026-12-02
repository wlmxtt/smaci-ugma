package com.ujgma.smaci.domain

import com.ujgma.smaci.domain.model.DeteccionConfirmada
import com.ujgma.smaci.domain.model.EstadoConciliacion
import com.ujgma.smaci.domain.model.HallazgoDominio

/**
 * Mapeo de códigos de criterio normativos según el tipo de ítem.
 */
private object CriteriosMapeo {
    fun obtenerCodigoAusencia(tipoItem: String): Pair<String, String> {
        return when (tipoItem.uppercase()) {
            "EXT" -> Pair("EXT-AUS", "Extintor de incendios ausente en el punto de control según COVENIN 1040 / NFPA 10")
            "BIE" -> Pair("BIE-AUS", "Boca de Incendio Equipada ausente o incompleta según COVENIN 1331 / NFPA 14")
            "PUL" -> Pair("PUL-AUS", "Pulsador manual de alarma de incendio ausente según COVENIN 823 / NFPA 72")
            "LUZ" -> Pair("LUZ-PIL", "Luz de emergencia inoperativa o ausente según COVENIN 1472 / NFPA 101")
            "SEÑ" -> Pair("EXT-SEN", "Señaletica de seguridad ausente o no visible según COVENIN 1052")
            "LET" -> Pair("SAL-LET", "Letrero de salida de emergencia ausente según COVENIN 187 / NFPA 101")
            "PTA" -> Pair("SAL-OBS", "Puerta de salida de emergencia no detectada o bloqueada según COVENIN 2239")
            else -> Pair("GEN-AUS", "Elemento de seguridad ausente en el punto de control")
        }
    }

    fun obtenerNivelRiesgo(codigoCriterio: String): String {
        return when (codigoCriterio) {
            "EXT-AUS", "BIE-AUS", "PUL-AUS", "SAL-OBS" -> "CRITICO"
            "LUZ-PIL", "SAL-LET" -> "ALTO"
            else -> "MEDIO"
        }
    }
}

/**
 * Componente de la capa domain encargado de conciliar las detecciones físicas confirmadas
 * contra las cantidades de ítems requeridos en el inventario esperado de un punto de control.
 */
object Conciliador {

    /**
     * Resultado de la conciliación de un punto de control.
     *
     * @property estado Estado general ([EstadoConciliacion.COMPLETO], [EstadoConciliacion.PARCIAL], [EstadoConciliacion.AUSENTE])
     * @property totalEsperados Suma total de ítems esperados en el punto de control
     * @property totalDetectados Suma total de ítems confirmados físicamente
     * @property hallazgos Lista de hallazgos normativos generados por faltantes o anomalías
     */
    data class ResultadoConciliacion(
        val estado: EstadoConciliacion,
        val totalEsperados: Int,
        val totalDetectados: Int,
        val hallazgos: List<HallazgoDominio>
    )

    /**
     * Concilia el inventario esperado de un punto de control con las detecciones confirmadas.
     *
     * @param puntoControlId Identificador del punto de control (ej. "PC-01")
     * @param zonaId Identificador de la zona asociada (ej. "Z1")
     * @param inventarioEsperado Mapa de tipo de ítem ("EXT", "SEÑ", etc.) a cantidad esperada
     * @param deteccionesConfirmadas Lista de detecciones confirmadas por el detector
     * @return [ResultadoConciliacion] con el estado de cumplimiento y hallazgos normativos
     */
    fun conciliarPuntoControl(
        puntoControlId: String,
        zonaId: String,
        inventarioEsperado: Map<String, Int>,
        deteccionesConfirmadas: List<DeteccionConfirmada>
    ): ResultadoConciliacion {
        if (inventarioEsperado.isEmpty()) {
            return ResultadoConciliacion(
                estado = EstadoConciliacion.COMPLETO,
                totalEsperados = 0,
                totalDetectados = 0,
                hallazgos = emptyList()
            )
        }

        // Conteo de detecciones agrupadas por tipo de ítem
        val conteoDetectado = mutableMapOf<String, Int>()
        for (deteccion in deteccionesConfirmadas) {
            val tipo = deteccion.caja.etiqueta.uppercase()
            conteoDetectado[tipo] = (conteoDetectado[tipo] ?: 0) + 1
        }

        var sumaEsperados = 0
        var sumaDetectados = 0
        val hallazgos = mutableListOf<HallazgoDominio>()

        for ((tipoItem, cantidadEsperada) in inventarioEsperado) {
            sumaEsperados += cantidadEsperada
            val cantidadDetectada = conteoDetectado[tipoItem.uppercase()] ?: 0
            sumaDetectados += minOf(cantidadDetectada, cantidadEsperada)

            // Faltantes = max(0, esperado - detectado)
            val faltantes = maxOf(0, cantidadEsperada - cantidadDetectada)

            if (faltantes > 0) {
                val (codigoCriterio, descripcionBase) = CriteriosMapeo.obtenerCodigoAusencia(tipoItem)
                val nivelRiesgo = CriteriosMapeo.obtenerNivelRiesgo(codigoCriterio)

                val detalleDescripcion = "$descripcionBase (Requeridos: $cantidadEsperada, Detectados: $cantidadDetectada, Faltantes: $faltantes)"

                hallazgos.add(
                    HallazgoDominio(
                        codigoCriterio = codigoCriterio,
                        tipoItem = tipoItem,
                        puntoControlId = puntoControlId,
                        zonaId = zonaId,
                        descripcion = detalleDescripcion,
                        nivelRiesgo = nivelRiesgo,
                        cantidadEsperada = cantidadEsperada,
                        cantidadDetectada = cantidadDetectada
                    )
                )
            }
        }

        val estado = when {
            sumaDetectados >= sumaEsperados -> EstadoConciliacion.COMPLETO
            sumaDetectados > 0 -> EstadoConciliacion.PARCIAL
            else -> EstadoConciliacion.AUSENTE
        }

        return ResultadoConciliacion(
            estado = estado,
            totalEsperados = sumaEsperados,
            totalDetectados = sumaDetectados,
            hallazgos = hallazgos
        )
    }
}
