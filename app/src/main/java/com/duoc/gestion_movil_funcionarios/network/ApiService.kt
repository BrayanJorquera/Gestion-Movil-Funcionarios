package com.duoc.gestion_movil_funcionarios.network

import com.duoc.gestion_movil_funcionarios.model.Documento
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.time.LocalDateTime

data class DocumentoDto(
    val id: String? = null,
    val titulo: String,
    val tipo: String,
    val autor: String,
    val estado: String = "Pendiente"
) {
    fun toDomain(): Documento {
        val tipoEnum = TipoDocumento.entries.find {
            it.etiqueta.equals(tipo, ignoreCase = true) || it.name.equals(tipo, ignoreCase = true)
        } ?: TipoDocumento.PERMISO_ADMINISTRATIVO

        val estadoEnum = EstadoDocumento.entries.find {
            it.etiqueta.equals(estado, ignoreCase = true) || it.name.equals(estado, ignoreCase = true)
        } ?: EstadoDocumento.PENDIENTE

        return Documento(
            id = id ?: "DOC-API",
            titulo = titulo,
            tipo = tipoEnum,
            estado = estadoEnum,
            autorCorreo = autor,
            autorNombre = autor.substringBefore("@"),
            fechaCarga = LocalDateTime.now()
        )
    }
}

interface ApiService {
    @GET("documentos")
    suspend fun getDocumentos(): List<DocumentoDto>

    @POST("documentos")
    suspend fun crearDocumento(@Body nuevoDoc: DocumentoDto): DocumentoDto

    @PUT("documentos/{id}/estado")
    suspend fun actualizarEstado(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): DocumentoDto
}