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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.ui.components.FormularioSubirDocumento
import com.duoc.gestion_movil_funcionarios.ui.components.TarjetaDocumento
import com.duoc.gestion_movil_funcionarios.viewmodel.DocumentoViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdministrativoScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit,
    documentoViewModel: DocumentoViewModel = viewModel()
) {
    val uiState by documentoViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        documentoViewModel.cargarDocumentos(soloPropios = false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión Administrativa") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (LogedUser.rol != Rol.PersonalAdministrativo) {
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
                    FormularioSubirDocumento(
                        onSubir = { titulo, tipo, uri ->
                            documentoViewModel.subirDocumento(titulo, tipo, uri, soloPropios = false)
                        }
                    )
                }

                uiState.error?.let { err ->
                    item { Text(err, color = MaterialTheme.colorScheme.error) }
                }
                uiState.mensaje?.let { msg ->
                    item { Text(msg, color = MaterialTheme.colorScheme.primary) }
                }

                item {
                    Text(
                        text = "Repositorio Central (${uiState.documentos.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(uiState.documentos, key = { it.id }) { doc ->
                    TarjetaDocumento(documento = doc, modoRevision = false)
                }
            }
        }
    }
}