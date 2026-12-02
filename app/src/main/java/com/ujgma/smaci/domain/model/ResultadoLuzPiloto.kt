package com.ujgma.smaci.domain.model

/**
 * Resultado de la inspección visual/cromática del indicador o luz piloto de carga/estado.
 *
 * @property pilotoEncendido Indica si la luz piloto fue identificada como encendida/operativa
 * @property valorSMedio Valor de Saturación medio en espacio HSV dentro de la región del piloto
 * @property valorVMedio Valor de Brillantez/Valor medio en espacio HSV dentro de la región del piloto
 * @property contraste Diferencia de contraste (percentil 99 vs mediana) en el canal de luminancia
 * @property areaPx Área en píxeles detectada para el componente piloto
 * @property detalle Mensaje descriptivo del análisis técnico
 */
data class ResultadoLuzPiloto(
    val pilotoEncendido: Boolean,
    val valorSMedio: Double,
    val valorVMedio: Double,
    val contraste: Double,
    val areaPx: Int,
    val detalle: String = ""
)
