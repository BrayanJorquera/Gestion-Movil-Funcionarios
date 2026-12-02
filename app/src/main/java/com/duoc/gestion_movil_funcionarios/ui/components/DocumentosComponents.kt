package com.duoc.gestion_movil_funcionarios.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.duoc.gestion_movil_funcionarios.model.Documento
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.RegistroAuditoria
import com.duoc.gestion_movil_funcionarios.model.TipoDocumento
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarraFiltroDocumentos(
    textoBusqueda: String,
    onTextoChange: (String) -> Unit,
    estadoSeleccionado: EstadoDocumento?,
    onEstadoChange: (EstadoDocumento?) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = textoBusqueda,
            onValueChange = onTextoChange,
            label = { Text("Buscar por título, ID o funcionario") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = estadoSeleccionado == null,
                onClick = { onEstadoChange(null) },
                label = { Text("Todos") }
            )
            EstadoDocumento.entries.forEach { estado ->
                FilterChip(
                    selected = estadoSeleccionado == estado,
                    onClick = {
                        onEstadoChange(if (estadoSeleccionado == estado) null else estado)
                    },
                    label = { Text(estado.etiqueta) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioSubirDocumento(
    onSubir: (titulo: String, tipo: TipoDocumento, uriArchivo: String?) -> Unit
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf(TipoDocumento.PERMISO_ADMINISTRATIVO) }
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var uriAdjunto by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
            uriAdjunto = "camera://captura_${System.currentTimeMillis()}.jpg"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoBitmap = null
            uriAdjunto = uri.toString()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Digitalizar / Cargar Documento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título del documento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Tipo de documento:", style = MaterialTheme.typography.labelMedium)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TipoDocumento.entries.forEach { tipo ->
                    FilterChip(
                        selected = tipoSeleccionado == tipo,
                        onClick = { tipoSeleccionado = tipo },
                        label = { Text(tipo.etiqueta) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (tienePermiso) {
                            cameraLauncher.launch(null)
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Cámara")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cámara")
                }

                OutlinedButton(
                    onClick = { filePickerLauncher.launch("*/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Archivo")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Archivo")
                }
            }

            fotoBitmap?.let { bmp ->
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Vista previa documento",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            }

            if (uriAdjunto != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Respaldo adjunto listo",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSubir(titulo, tipoSeleccionado, uriAdjunto)
                    if (titulo.isNotBlank()) {
                        titulo = ""
                        fotoBitmap = null
                        uriAdjunto = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar en Repositorio")
            }
        }
    }
}

@Composable
fun TarjetaDocumento(
    documento: Documento,
    modoRevision: Boolean = false,
    onAprobar: (String) -> Unit = {},
    onRechazar: (String, String) -> Unit = { _, _ -> }
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm") }
    var mostrarRechazo by remember { mutableStateOf(false) }
    var motivoRechazo by remember { mutableStateOf("") }
    var verDetalleAdjunto by remember { mutableStateOf(false) }

    val colorEstado = when (documento.estado) {
        EstadoDocumento.APROBADO -> Color(0xFF2E7D32)
        EstadoDocumento.RECHAZADO -> MaterialTheme.colorScheme.error
        EstadoDocumento.PENDIENTE -> Color(0xFFEF6C00)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${documento.id} • ${documento.tipo.etiqueta}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = documento.estado.etiqueta,
                    color = colorEstado,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = documento.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Funcionario: ${documento.autorNombre}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Carga: ${documento.fechaCarga.format(formatter)}",
                style = MaterialTheme.typography.bodySmall
            )

            if (documento.uriArchivo != null) {
                TextButton(
                    onClick = { verDetalleAdjunto = !verDetalleAdjunto },
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = if (verDetalleAdjunto) "Ocultar respaldo adjunto" else "Ver respaldo digitalizado",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                if (verDetalleAdjunto) {
                    Text(
                        text = "Origen: ${documento.uriArchivo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (documento.observacion.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Obs: ${documento.observacion}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            if (modoRevision && documento.estado == EstadoDocumento.PENDIENTE) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onAprobar(documento.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Aprobar")
                    }
                    OutlinedButton(
                        onClick = { mostrarRechazo = !mostrarRechazo },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Rechazar")
                    }
                }

                if (mostrarRechazo) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motivoRechazo,
                        onValueChange = { motivoRechazo = it },
                        label = { Text("Motivo del rechazo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            onRechazar(documento.id, motivoRechazo)
                            motivoRechazo = ""
                            mostrarRechazo = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirmar Rechazo")
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaAuditoria(registro: RegistroAuditoria) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss") }
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${registro.accion.etiqueta} • ${registro.documentoId}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "Documento: ${registro.documentoTitulo}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Usuario: ${registro.usuarioCorreo} (${registro.usuarioRol})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Fecha/Hora: ${registro.fechaHora.format(formatter)}",
                style = MaterialTheme.typography.bodySmall
            )
            if (registro.detalle.isNotBlank()) {
                Text(
                    text = "Detalle: ${registro.detalle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}