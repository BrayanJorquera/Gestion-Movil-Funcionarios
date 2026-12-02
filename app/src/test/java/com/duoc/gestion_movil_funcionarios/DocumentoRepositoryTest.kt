package com.duoc.gestion_movil_funcionarios

import com.duoc.gestion_movil_funcionarios.model.AccionAuditoria
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import com.duoc.gestion_movil_funcionarios.repository.DocumentoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class DocumentoRepositoryTest : StringSpec({

    "agregarDocumento debe guardar el documento en estado PENDIENTE y registrar auditoría" {
        val doc = DocumentoRepository.agregarDocumento(
            titulo = "Certificado Test",
            tipo = TipoDocumento.CERTIFICADO,
            autorCorreo = "Funcionario_M@salud.cmq.cl",
            autorNombre = "Funcionario Mañana",
            uriArchivo = "content://archivo/test.pdf",
            rolUsuario = "FuncionarioSalud"
        )

        doc.estado shouldBe EstadoDocumento.PENDIENTE
        DocumentoRepository.obtenerAuditoria().first().documentoId shouldBe doc.id
        DocumentoRepository.obtenerAuditoria().first().accion shouldBe AccionAuditoria.CREACION
    }

    "actualizarEstado debe cambiar el estado a APROBADO y registrar trazabilidad" {
        val doc = DocumentoRepository.agregarDocumento(
            titulo = "Permiso Administrativo Test",
            tipo = TipoDocumento.PERMISO_ADMINISTRATIVO,
            autorCorreo = "Funcionario_T@salud.cmq.cl",
            autorNombre = "Funcionario Tarde",
            uriArchivo = null,
            rolUsuario = "FuncionarioSalud"
        )

        val actualizado = DocumentoRepository.actualizarEstado(
            documentoId = doc.id,
            nuevoEstado = EstadoDocumento.APROBADO,
            observacion = "Aprobado por Jefatura",
            revisorCorreo = "Jefatura@salud.cmq.cl",
            revisorRol = "JefaturaCentro"
        )

        actualizado shouldBe true
        DocumentoRepository.obtenerTodos().find { it.id == doc.id }?.estado shouldBe EstadoDocumento.APROBADO
        DocumentoRepository.obtenerAuditoria().first().accion shouldBe AccionAuditoria.APROBACION
    }
})