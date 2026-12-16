package com.duoc.gestion_movil_funcionarios.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.launch

data class DocumentoUiState(
    val cargando: Boolean = false,
    val documentos: List<Documento> = emptyList(),
    val auditoria: List<RegistroAuditoria> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
)

class DocumentoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentoUiState())
    val uiState: StateFlow<DocumentoUiState> = _uiState.asStateFlow()

    fun cargarDocumentos(soloPropios: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val todos = DocumentoRepository.sincronizarDesdeApi()
                val filtrados = if (soloPropios) {
                    todos.filter { it.autorCorreo.equals(LogedUser.correo, ignoreCase = true) }
                } else {
                    todos
                }
                _uiState.update {
                    it.copy(
                        cargando = false,
                        documentos = filtrados,
                        auditoria = DocumentoRepository.obtenerAuditoria(),
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "Error al conectar con API REST: ${e.localizedMessage ?: "Servidor no disponible"}"
                    )
                }
            }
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

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                DocumentoRepository.agregarDocumentoApi(
                    titulo = titulo,
                    tipo = tipo,
                    autorCorreo = LogedUser.correo,
                    rolUsuario = LogedUser.rol::class.simpleName ?: "Desconocido"
                )
                cargarDocumentos(soloPropios)
                _uiState.update { it.copy(cargando = false, mensaje = "Documento enviado al servidor (POST).", error = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "Error al enviar documento (POST): ${e.localizedMessage}")
                }
            }
        }
    }

    fun aprobarDocumento(documentoId: String, observacion: String = "Aprobado conforme") {
        actualizarEstadoRemoto(documentoId, EstadoDocumento.APROBADO, observacion, "Documento aprobado en servidor (PUT).")
    }

    fun rechazarDocumento(documentoId: String, observacion: String) {
        if (observacion.isBlank()) {
            _uiState.update { it.copy(error = "Debes indicar un motivo para rechazar.") }
            return
        }
        actualizarEstadoRemoto(documentoId, EstadoDocumento.RECHAZADO, observacion, "Documento rechazado en servidor (PUT).")
    }

    private fun actualizarEstadoRemoto(
        documentoId: String,
        estado: EstadoDocumento,
        observacion: String,
        mensajeExito: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                DocumentoRepository.actualizarEstadoApi(
                    documentoId = documentoId,
                    nuevoEstado = estado,
                    observacion = observacion,
                    revisorCorreo = LogedUser.correo,
                    revisorRol = LogedUser.rol::class.simpleName ?: "Desconocido"
                )
                cargarDocumentos(soloPropios = false)
                _uiState.update { it.copy(cargando = false, mensaje = mensajeExito, error = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "Error al actualizar estado (PUT): ${e.localizedMessage}")
                }
            }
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