package com.duoc.gestion_movil_funcionarios.repository

import com.duoc.gestion_movil_funcionarios.model.AccionAuditoria
import com.duoc.gestion_movil_funcionarios.model.Documento
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.RegistroAuditoria
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import com.duoc.gestion_movil_funcionarios.network.DocumentoDto
import com.duoc.gestion_movil_funcionarios.network.RetrofitClient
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
        )
    )

    private val registrosAuditoria = mutableListOf<RegistroAuditoria>()

    //==========MÉTODOS CONECTADOS A API REST==========

    suspend fun sincronizarDesdeApi(): List<Documento> {
        val remotos = RetrofitClient.apiService.getDocumentos().map { it.toDomain() }
        documentos.clear()
        documentos.addAll(remotos)
        return documentos.toList()
    }

    suspend fun agregarDocumentoApi(
        titulo: String,
        tipo: TipoDocumento,
        autorCorreo: String,
        rolUsuario: String
    ): Documento {
        val dto = DocumentoDto(
            titulo = titulo.trim(),
            tipo = tipo.etiqueta,
            autor = autorCorreo,
            estado = EstadoDocumento.PENDIENTE.etiqueta
        )
        val creado = RetrofitClient.apiService.crearDocumento(dto).toDomain()
        documentos.add(0, creado)
        registrarEvento(
            documento = creado,
            usuarioCorreo = autorCorreo,
            usuarioRol = rolUsuario,
            accion = AccionAuditoria.CREACION,
            detalle = "Registrado vía API REST (POST)"
        )
        return creado
    }

    suspend fun actualizarEstadoApi(
        documentoId: String,
        nuevoEstado: EstadoDocumento,
        observacion: String,
        revisorCorreo: String,
        revisorRol: String
    ): Boolean {
        val actualizadoDto = RetrofitClient.apiService.actualizarEstado(
            id = documentoId,
            body = mapOf("estado" to nuevoEstado.etiqueta)
        )
        val index = documentos.indexOfFirst { it.id == documentoId }
        val actualizado = actualizadoDto.toDomain().copy(observacion = observacion.trim())
        if (index != -1) {
            documentos[index] = actualizado
        }
        val accion = when (nuevoEstado) {
            EstadoDocumento.APROBADO -> AccionAuditoria.APROBACION
            EstadoDocumento.RECHAZADO -> AccionAuditoria.RECHAZO
            EstadoDocumento.PENDIENTE -> AccionAuditoria.VISUALIZACION
        }
        registrarEvento(actualizado, revisorCorreo, revisorRol, accion, observacion)
        return true
    }

    //============MÉTODOS LOCALES (MANTENIDOS PARA COMPATIBILIDAD CON TESTS==========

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
        registrarEvento(nuevoDoc, autorCorreo, rolUsuario, AccionAuditoria.CREACION, "Creación local")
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

        val accion = if (nuevoEstado == EstadoDocumento.APROBADO) {
            AccionAuditoria.APROBACION
        } else {
            AccionAuditoria.RECHAZO
        }

        registrarEvento(
            documento = actualizado,
            usuarioCorreo = revisorCorreo,
            usuarioRol = revisorRol,
            accion = accion,
            detalle = observacion.trim().ifBlank { "Estado actualizado a ${nuevoEstado.etiqueta}" }
        )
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