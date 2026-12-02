package com.ujgma.smaci.domain.model

/**
 * Representa una no conformidad o hallazgo técnico detectado en el dominio normativo COVENIN/NFPA.
 *
 * @property codigoCriterio Código de la norma incumplida (ej. "EXT-AUS", "EXT-OBS", "BIE-ABI")
 * @property tipoItem Categoría del ítem ("EXT", "SEÑ", "BIE", "PUL", "LUZ", "LET", "PTA")
 * @property puntoControlId Identificador del punto de control (ej. "PC-01")
 * @property zonaId Identificador de la zona asociada (ej. "Z1")
 * @property descripcion Explicación detallada del hallazgo normativo
 * @property nivelRiesgo Nivel de severidad normativo ("CRITICO", "ALTO", "MEDIO", "BAJO")
 * @property cantidadEsperada Número de elementos requeridos según inventario
 * @property cantidadDetectada Número de elementos confirmados físicamente
 */
data class HallazgoDominio(
    val codigoCriterio: String,
    val tipoItem: String,
    val puntoControlId: String,
    val zonaId: String,
    val descripcion: String,
    val nivelRiesgo: String,
    val cantidadEsperada: Int,
    val cantidadDetectada: Int
)
