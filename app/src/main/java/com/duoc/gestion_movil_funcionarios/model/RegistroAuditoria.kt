package com.duoc.gestion_movil_funcionarios.model

import java.time.LocalDateTime

enum class AccionAuditoria(val etiqueta: String) {
    CREACION("Carga de documento"),
    VISUALIZACION("Visualización"),
    APROBACION("Aprobación"),
    RECHAZO("Rechazo")
}

data class RegistroAuditoria(
    val id: String,
    val documentoId: String,
    val documentoTitulo: String,
    val usuarioCorreo: String,
    val usuarioRol: String,
    val accion: AccionAuditoria,
    val fechaHora: LocalDateTime = LocalDateTime.now(),
    val detalle: String = ""
)