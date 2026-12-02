package com.duoc.gestion_movil_funcionarios.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.EstadoDocumento
import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.viewmodel.DocumentoViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit,
    documentoViewModel: DocumentoViewModel = viewModel()
) {
    val items = listOf(Screen.Home, Screen.Profile)
    var selectedItem by remember { mutableStateOf(0) }
    val uiState by documentoViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        documentoViewModel.cargarDocumentos(soloPropios = false)
    }

    val pendientes = uiState.documentos.count { it.estado == EstadoDocumento.PENDIENTE }
    val aprobados = uiState.documentos.count { it.estado == EstadoDocumento.APROBADO }
    val rechazados = uiState.documentos.count { it.estado == EstadoDocumento.RECHAZADO }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio • CMQ Salud") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            viewModel.navigateTo(screen)
                        },
                        label = { Text(text = if (screen == Screen.Home) "Inicio" else "Perfil") },
                        icon = {
                            Icon(
                                imageVector = if (screen == Screen.Home) Icons.Default.Home else Icons.Default.Person,
                                contentDescription = screen.route
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Departamento de Salud CMQ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (LogedUser.logged) "Bienvenido/a, ${LogedUser.nombre}" else "Sesión no iniciada",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (LogedUser.logged) {
                        Text(
                            text = "Jornada laboral activa • Control RBAC habilitado",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Text(
                text = "Resumen Documental",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$pendientes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFFEF6C00))
                        Text("Pendientes", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$aprobados", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Aprobados", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$rechazados", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Text("Rechazados", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Módulo Asignado a tu Perfil",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (LogedUser.rol) {
                            Rol.FuncionarioSalud -> "Digitaliza permisos, licencias o certificados con cámara o archivo y consulta su estado."
                            Rol.PersonalAdministrativo -> "Gestiona y carga documentación operativa al repositorio central del centro."
                            Rol.JefaturaCentro -> "Revisa, aprueba o rechaza solicitudes pendientes del personal."
                            Rol.RecursosHumanos -> "Valida expedientes laborales, licencias y respaldos de funcionarios."
                            Rol.AdministradorSistema -> "Supervisa cuentas institucionales, roles RBAC y estado de turnos."
                            Rol.AreaTICiberseguridad -> "Audita eventos de seguridad, trazabilidad y registros de acceso."
                            Rol.SupervisorInstitucional -> "Controla la bitácora completa de movimientos documentales."
                            else -> "Inicia sesión para habilitar tu panel."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val destino = when (LogedUser.rol) {
                                Rol.FuncionarioSalud -> Screen.Funcionario
                                Rol.PersonalAdministrativo -> Screen.Administrativo
                                Rol.JefaturaCentro -> Screen.Jefatura
                                Rol.RecursosHumanos -> Screen.RrHh
                                Rol.AdministradorSistema -> Screen.Admin
                                Rol.AreaTICiberseguridad -> Screen.Tecnologias
                                Rol.SupervisorInstitucional -> Screen.Supervistor
                                else -> Screen.Login
                            }
                            viewModel.navigateTo(destino)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (LogedUser.logged) "Abrir mi Panel de Trabajo" else "Ir a Iniciar Sesión")
                    }
                }
            }
        }
    }
}