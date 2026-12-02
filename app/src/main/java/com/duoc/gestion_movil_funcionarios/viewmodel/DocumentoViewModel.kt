package com.duoc.gestion_movil_funcionarios.viewmodel

import androidx.lifecycle.ViewModel
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.Documento
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.RegistroAuditoria
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import com.duoc.gestion_movil_funcionarios.repository.DocumentoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DocumentoUiState(
    val documentos: List<Documento> = emptyList(),
    val auditoria: List<RegistroAuditoria> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
)

class DocumentoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentoUiState())
    val uiState: StateFlow<DocumentoUiState> = _uiState.asStateFlow()

    fun cargarDocumentos(soloPropios: Boolean = false) {
        val lista = if (soloPropios) {
            DocumentoRepository.obtenerPorAutor(LogedUser.correo)
        } else {
            DocumentoRepository.obtenerTodos()
        }
        _uiState.update {
            it.copy(
                documentos = lista,
                auditoria = DocumentoRepository.obtenerAuditoria()
            )
        }
    }

    fun subirDocumento(
        titulo: String,
        tipo: TipoDocumento,
        uriArchivo: String?,
        soloPropios: Boolean = true
    ) {
        if (titulo.isBlank()) {
            _uiState.update { it.copy(error = "El título del documento es obligatorio.") }
            return
        }

        DocumentoRepository.agregarDocumento(
            titulo = titulo,
            tipo = tipo,
            autorCorreo = LogedUser.correo,
            autorNombre = LogedUser.nombre,
            uriArchivo = uriArchivo,
            rolUsuario = LogedUser.rol::class.simpleName ?: "Desconocido"
        )
        cargarDocumentos(soloPropios)
        _uiState.update { it.copy(mensaje = "Documento cargado correctamente.", error = null) }
    }

    fun aprobarDocumento(documentoId: String, observacion: String = "Aprobado conforme") {
        val ok = DocumentoRepository.actualizarEstado(
            documentoId = documentoId,
            nuevoEstado = EstadoDocumento.APROBADO,
            observacion = observacion,
            revisorCorreo = LogedUser.correo,
            revisorRol = LogedUser.rol::class.simpleName ?: "Desconocido"
        )
        if (ok) {
            cargarDocumentos(soloPropios = false)
            _uiState.update { it.copy(mensaje = "Documento aprobado.", error = null) }
        } else {
            _uiState.update { it.copy(error = "No se encontró el documento.") }
        }
    }

    fun rechazarDocumento(documentoId: String, observacion: String) {
        if (observacion.isBlank()) {
            _uiState.update { it.copy(error = "Debes indicar un motivo para rechazar.") }
            return
        }
        val ok = DocumentoRepository.actualizarEstado(
            documentoId = documentoId,
            nuevoEstado = EstadoDocumento.RECHAZADO,
            observacion = observacion,
            revisorCorreo = LogedUser.correo,
            revisorRol = LogedUser.rol::class.simpleName ?: "Desconocido"
        )
        if (ok) {
            cargarDocumentos(soloPropios = false)
            _uiState.update { it.copy(mensaje = "Documento rechazado.", error = null) }
        } else {
            _uiState.update { it.copy(error = "No se encontró el documento.") }
        }
    }

    fun registrarAcceso(documentoId: String) {
        DocumentoRepository.registrarVisualizacion(
            documentoId = documentoId,
            usuarioCorreo = LogedUser.correo,
            usuarioRol = LogedUser.rol::class.simpleName ?: "Desconocido"
        )
        _uiState.update { it.copy(auditoria = DocumentoRepository.obtenerAuditoria()) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null, error = null) }
    }
}