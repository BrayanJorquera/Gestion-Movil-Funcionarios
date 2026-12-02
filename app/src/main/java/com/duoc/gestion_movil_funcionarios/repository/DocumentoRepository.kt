package com.duoc.gestion_movil_funcionarios.repository

import com.duoc.gestion_movil_funcionarios.model.AccionAuditoria
import com.duoc.gestion_movil_funcionarios.model.Documento
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.RegistroAuditoria
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import java.time.LocalDateTime
import java.util.UUID

object DocumentoRepository {

    private val documentos = mutableListOf(
        Documento(
            id = "DOC-001",
            titulo = "Solicitud Permiso Administrativo",
            tipo = TipoDocumento.PERMISO_ADMINISTRATIVO,
            estado = EstadoDocumento.PENDIENTE,
            autorCorreo = "Funcionario_M@salud.cmq.cl",
            autorNombre = "Funcionario Mañana",
            fechaCarga = LocalDateTime.now().minusDays(2)
        ),
        Documento(
            id = "DOC-002",
            titulo = "Licencia Médica Reposo 3 días",
            tipo = TipoDocumento.LICENCIA_MEDICA,
            estado = EstadoDocumento.APROBADO,
            autorCorreo = "Funcionario_T@salud.cmq.cl",
            autorNombre = "Funcionario Tarde",
            fechaCarga = LocalDateTime.now().minusDays(5),
            observacion = "Validado por RRHH"
        ),
        Documento(
            id = "DOC-003",
            titulo = "Certificado Capacitación IAAS",
            tipo = TipoDocumento.CERTIFICADO,
            estado = EstadoDocumento.PENDIENTE,
            autorCorreo = "Administrativo_M@salud.cmq.cl",
            autorNombre = "Administrativo Mañana",
            fechaCarga = LocalDateTime.now().minusHours(6)
        )
    )

    private val registrosAuditoria = mutableListOf(
        RegistroAuditoria(
            id = "AUD-001",
            documentoId = "DOC-002",
            documentoTitulo = "Licencia Médica Reposo 3 días",
            usuarioCorreo = "RRHH@salud.cmq.cl",
            usuarioRol = "RecursosHumanos",
            accion = AccionAuditoria.APROBACION,
            fechaHora = LocalDateTime.now().minusDays(4),
            detalle = "Validado por RRHH"
        )
    )

    fun obtenerTodos(): List<Documento> = documentos.toList()

    fun obtenerPorAutor(correo: String): List<Documento> =
        documentos.filter { it.autorCorreo.equals(correo, ignoreCase = true) }

    fun obtenerPorEstado(estado: EstadoDocumento): List<Documento> =
        documentos.filter { it.estado == estado }

    fun agregarDocumento(
        titulo: String,
        tipo: TipoDocumento,
        autorCorreo: String,
        autorNombre: String,
        uriArchivo: String?,
        rolUsuario: String
    ): Documento {
        val nuevoId = "DOC-${UUID.randomUUID().toString().take(6).uppercase()}"
        val nuevoDoc = Documento(
            id = nuevoId,
            titulo = titulo.trim(),
            tipo = tipo,
            estado = EstadoDocumento.PENDIENTE,
            autorCorreo = autorCorreo,
            autorNombre = autorNombre,
            fechaCarga = LocalDateTime.now(),
            uriArchivo = uriArchivo
        )
        documentos.add(0, nuevoDoc)
        registrarEvento(
            documento = nuevoDoc,
            usuarioCorreo = autorCorreo,
            usuarioRol = rolUsuario,
            accion = AccionAuditoria.CREACION,
            detalle = if (uriArchivo != null) "Con archivo adjunto" else "Sin archivo adjunto"
        )
        return nuevoDoc
    }

    fun actualizarEstado(
        documentoId: String,
        nuevoEstado: EstadoDocumento,
        observacion: String,
        revisorCorreo: String,
        revisorRol: String
    ): Boolean {
        val index = documentos.indexOfFirst { it.id == documentoId }
        if (index == -1) return false

        val actualizado = documentos[index].copy(
            estado = nuevoEstado,
            observacion = observacion.trim()
        )
        documentos[index] = actualizado

        val accion = when (nuevoEstado) {
            EstadoDocumento.APROBADO -> AccionAuditoria.APROBACION
            EstadoDocumento.RECHAZADO -> AccionAuditoria.RECHAZO
            EstadoDocumento.PENDIENTE -> AccionAuditoria.VISUALIZACION
        }
        registrarEvento(actualizado, revisorCorreo, revisorRol, accion, observacion)
        return true
    }

    fun registrarVisualizacion(documentoId: String, usuarioCorreo: String, usuarioRol: String) {
        val doc = documentos.find { it.id == documentoId } ?: return
        registrarEvento(doc, usuarioCorreo, usuarioRol, AccionAuditoria.VISUALIZACION, "Consulta de documento")
    }

    fun obtenerAuditoria(): List<RegistroAuditoria> = registrosAuditoria.toList()

    private fun registrarEvento(
        documento: Documento,
        usuarioCorreo: String,
        usuarioRol: String,
        accion: AccionAuditoria,
        detalle: String
    ) {
        registrosAuditoria.add(
            0,
            RegistroAuditoria(
                id = "AUD-${UUID.randomUUID().toString().take(6).uppercase()}",
                documentoId = documento.id,
                documentoTitulo = documento.titulo,
                usuarioCorreo = usuarioCorreo,
                usuarioRol = usuarioRol,
                accion = accion,
                fechaHora = LocalDateTime.now(),
                detalle = detalle
            )
        )
    }
}