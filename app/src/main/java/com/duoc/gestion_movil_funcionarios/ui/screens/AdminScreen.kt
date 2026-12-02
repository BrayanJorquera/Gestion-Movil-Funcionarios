package com.duoc.gestion_movil_funcionarios.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.repository.UsuarioRepository
import com.duoc.gestion_movil_funcionarios.viewmodel.DocumentoViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit,
    documentoViewModel: DocumentoViewModel = viewModel()
) {
    val uiState by documentoViewModel.uiState.collectAsState()

    val correosSistema = remember {
        listOf(
            "Funcionario_M@salud.cmq.cl",
            "Funcionario_T@salud.cmq.cl",
            "Administrativo_M@salud.cmq.cl",
            "Administrativo_T@salud.cmq.cl",
            "Jefatura@salud.cmq.cl",
            "RRHH@salud.cmq.cl",
            "Administrador@salud.cmq.cl",
            "AreaTIC@salud.cmq.cl",
            "Supervisor@salud.cmq.cl"
        )
    }

    LaunchedEffect(Unit) {
        documentoViewModel.cargarDocumentos(soloPropios = false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administración del Sistema") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (LogedUser.rol != Rol.AdministradorSistema) {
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Estado de Plataforma CMQ", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• Cuentas institucionales activas: ${correosSistema.size}", style = MaterialTheme.typography.bodySmall)
                            Text("• Documentos en repositorio: ${uiState.documentos.size}", style = MaterialTheme.typography.bodySmall)
                            Text("• Eventos de auditoría: ${uiState.auditoria.size}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text(
                        text = "Directorio de Usuarios y Turnos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(correosSistema) { correo ->
                    val usuario = UsuarioRepository.obtenerUsuarioPorCorreo(correo)
                    val enTurno = UsuarioRepository.estaEnTurno(correo)
                    val nombreRol = when (usuario?.rol) {
                        Rol.FuncionarioSalud -> "Funcionario del área de salud"
                        Rol.PersonalAdministrativo -> "Personal Administrativo"
                        Rol.JefaturaCentro -> "Jefatura del centro"
                        Rol.RecursosHumanos -> "Área de recursos humanos"
                        Rol.AdministradorSistema -> "Administrador del sistema"
                        Rol.AreaTICiberseguridad -> "Área TI y Ciberseguridad"
                        Rol.SupervisorInstitucional -> "Supervisor Institucional"
                        else -> "-"
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = usuario?.nombre ?: correo,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (enTurno) "En Turno" else "Fuera de Turno",
                                    color = if (enTurno) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = correo, style = MaterialTheme.typography.bodySmall)
                            Text(text = "Perfil: $nombreRol", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}