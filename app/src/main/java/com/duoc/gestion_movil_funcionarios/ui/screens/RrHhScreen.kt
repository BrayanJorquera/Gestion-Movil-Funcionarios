package com.duoc.gestion_movil_funcionarios.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.ui.components.BarraFiltroDocumentos
import com.duoc.gestion_movil_funcionarios.ui.components.TarjetaDocumento
import com.duoc.gestion_movil_funcionarios.viewmodel.DocumentoViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RrHhScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit,
    documentoViewModel: DocumentoViewModel = viewModel()
) {
    val uiState by documentoViewModel.uiState.collectAsState()
    var busqueda by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf<EstadoDocumento?>(null) }

    val documentosFiltrados = remember(uiState.documentos, busqueda, filtroEstado) {
        uiState.documentos.filter { doc ->
            val coincideEstado = filtroEstado == null || doc.estado == filtroEstado
            val coincideTexto = busqueda.isBlank() ||
                    doc.titulo.contains(busqueda, ignoreCase = true) ||
                    doc.autorNombre.contains(busqueda, ignoreCase = true) ||
                    doc.id.contains(busqueda, ignoreCase = true)
            coincideEstado && coincideTexto
        }
    }

    LaunchedEffect(Unit) {
        documentoViewModel.cargarDocumentos(soloPropios = false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recursos Humanos") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (LogedUser.rol != Rol.RecursosHumanos) {
            Box(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes permisos para acceder a esta pantalla.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    BarraFiltroDocumentos(
                        textoBusqueda = busqueda,
                        onTextoChange = { busqueda = it },
                        estadoSeleccionado = filtroEstado,
                        onEstadoChange = { filtroEstado = it }
                    )
                }
                if (uiState.cargando) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Sincronizando con servidor...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                uiState.error?.let { err ->
                    item { Text(err, color = MaterialTheme.colorScheme.error) }
                }
                uiState.mensaje?.let { msg ->
                    item { Text(msg, color = MaterialTheme.colorScheme.primary) }
                }

                item {
                    Text(
                        text = "Expedientes y Solicitudes (${documentosFiltrados.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(documentosFiltrados, key = { it.id }) { doc ->
                    TarjetaDocumento(
                        documento = doc,
                        modoRevision = true,
                        onAprobar = { id -> documentoViewModel.aprobarDocumento(id) },
                        onRechazar = { id, motivo -> documentoViewModel.rechazarDocumento(id, motivo) }
                    )
                }
            }
        }
    }
}