package com.duoc.gestion_movil_funcionarios.model

import java.time.LocalDateTime

enum class EstadoDocumento(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado")
}

enum class TipoDocumento(val etiqueta: String) {
    LICENCIA_MEDICA("Licencia Médica"),
    PERMISO_ADMINISTRATIVO("Permiso Administrativo"),
    CERTIFICADO("Certificado"),
    FORMULARIO_INTERNO("Formulario Interno"),
    OTRO("Otro")
}

data class Documento(
    val id: String,
    val titulo: String,
    val tipo: TipoDocumento,
    val estado: EstadoDocumento = EstadoDocumento.PENDIENTE,
    val autorCorreo: String,
    val autorNombre: String,
    val fechaCarga: LocalDateTime = LocalDateTime.now(),
    val uriArchivo: String? = null,
    val observacion: String = ""
)