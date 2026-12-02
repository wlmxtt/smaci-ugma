package com.ujgma.smaci.domain

import com.ujgma.smaci.domain.model.CajaDeteccion
import com.ujgma.smaci.domain.model.ResultadoObstruccion

/**
 * Regla de dominio que evalúa si un equipo de seguridad (extintor, BIE, pulsador) o salida de emergencia
 * se encuentra físicamente obstruido por uno o más objetos obstaculizadores detectados.
 */
object ReglaObstruccion {

    /**
     * Evalúa la condición de obstrucción para un equipo o salida dada una lista de obstáculos.
     *
     * @param equipo Caja delimitadora del equipo o salida
     * @param obstaculos Lista de cajas detectadas identificadas como posibles obstáculos
     * @param ancho Ancho del marco o sistema de coordenadas de referencia
     * @param alto Alto del marco o sistema de coordenadas de referencia
     * @return [ResultadoObstruccion] con el dictamen técnico de obstrucción
     */
    fun evaluarObstruccion(
        equipo: CajaDeteccion,
        obstaculos: List<CajaDeteccion>,
        ancho: Float = 1.0f,
        alto: Float = 1.0f
    ): ResultadoObstruccion {
        if (obstaculos.isEmpty()) {
            return ResultadoObstruccion(
                estaObstruido = false,
                porcentajeCobertura = 0f,
                distanciaNormalizada = Float.MAX_VALUE,
                detalle = "No hay obstáculos presentes en la escena"
            )
        }

        val esSalida = equipo.etiqueta.equals("PTA", ignoreCase = true) ||
                equipo.etiqueta.contains("SALIDA", ignoreCase = true)

        val umbralCobertura = if (esSalida) {
            Umbrales.obsCoberturaSalida
        } else {
            Umbrales.obsCoberturaEquipo
        }

        var mayorCobertura = 0f
        var menorDistancia = Float.MAX_VALUE
        var obstaculoCritico: CajaDeteccion? = null

        for (obstaculo in obstaculos) {
            val cobertura = Geometria.calcularCobertura(equipo, obstaculo)
            val distancia = Geometria.calcularDistanciaNormalizada(equipo, obstaculo, ancho, alto)

            if (cobertura > mayorCobertura) {
                mayorCobertura = cobertura
                obstaculoCritico = obstaculo
            }

            if (distancia < menorDistancia) {
                menorDistancia = distancia
            }

            // Si sobrepasa el umbral de cobertura o la distancia crítica de interferencia cercana
            val obstruidoPorCobertura = cobertura >= umbralCobertura
            val obstruidoPorProximidad = distancia <= Umbrales.obsDistanciaNorm && cobertura > 0.05f

            if (obstruidoPorCobertura || obstruidoPorProximidad) {
                val motivo = if (obstruidoPorCobertura) {
                    "Cobertura del ${(cobertura * 100).toInt()}% supera umbral del ${(umbralCobertura * 100).toInt()}%"
                } else {
                    "Interferencia por proximidad física (distancia norm: ${"%.2f".format(distancia)})"
                }

                return ResultadoObstruccion(
                    estaObstruido = true,
                    porcentajeCobertura = cobertura,
                    distanciaNormalizada = distancia,
                    obstaculo = obstaculo,
                    detalle = "Obstrucción detectada en ${equipo.etiqueta}: $motivo"
                )
            }
        }

        return ResultadoObstruccion(
            estaObstruido = false,
            porcentajeCobertura = mayorCobertura,
            distanciaNormalizada = menorDistancia,
            obstaculo = obstaculoCritico,
            detalle = "Equipo con libre acceso. Cobertura máxima: ${(mayorCobertura * 100).toInt()}%"
        )
    }
}
