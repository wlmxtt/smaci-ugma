package com.ujgma.smaci.domain

import com.ujgma.smaci.domain.model.CajaDeteccion
import com.ujgma.smaci.domain.model.DeteccionConfirmada

/**
 * Filtro de votación temporal mediante ventana deslizante para estabilizar detecciones.
 * Requiere que una clase de ítem aparezca al menos [kConfirmacion] veces en los últimos [nVentana] frames.
 */
class VotacionTemporal(
    val nVentana: Int = Umbrales.votacionN,
    val kConfirmacion: Int = Umbrales.votacionK,
    val umbralIoUSimilitud: Float = Umbrales.nmsIou
) {
    private val historial = mutableListOf<Pair<Long, List<CajaDeteccion>>>()

    /**
     * Procesa un nuevo conjunto de detecciones asociadas a un número de frame.
     *
     * @param frameId Identificador consecutivo del frame
     * @param deteccionesActuales Lista de detecciones obtenidas en el frame actual
     * @return Lista de [DeteccionConfirmada] que superaron la votación temporal (>= k de N)
     */
    @Synchronized
    fun procesarFrame(
        frameId: Long,
        deteccionesActuales: List<CajaDeteccion>
    ): List<DeteccionConfirmada> {
        // Mantener la ventana deslizante recortada a N frames
        historial.add(Pair(frameId, deteccionesActuales))
        if (historial.size > nVentana) {
            historial.removeAt(0)
        }

        val confirmadas = mutableListOf<DeteccionConfirmada>()

        for (deteccion in deteccionesActuales) {
            var conteoCoincidencias = 0

            for ((_, deteccionesFrame) in historial) {
                val coincide = deteccionesFrame.any { otra ->
                    otra.etiqueta.equals(deteccion.etiqueta, ignoreCase = true) &&
                            (Geometria.calcularIoU(deteccion, otra) >= umbralIoUSimilitud ||
                                    Geometria.calcularDistanciaNormalizada(deteccion, otra) < 0.15f)
                }
                if (coincide) {
                    conteoCoincidencias++
                }
            }

            if (conteoCoincidencias >= kConfirmacion) {
                confirmadas.add(
                    DeteccionConfirmada(
                        caja = deteccion,
                        frameId = frameId,
                        aparicionesEnVentana = conteoCoincidencias
                    )
                )
            }
        }

        return confirmadas
    }

    /**
     * Limpia el historial acumulado en la ventana temporal.
     */
    @Synchronized
    fun reiniciar() {
        historial.clear()
    }
}
