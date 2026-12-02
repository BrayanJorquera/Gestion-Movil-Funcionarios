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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.Screen
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit
) {
    val horaActual = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }
    val diaActual = remember { LocalDate.now().dayOfWeek.name }
    val enTurno = remember(LogedUser.correo) {
        if (LogedUser.logged) UsuarioRepository.estaEnTurno(LogedUser.correo) else false
    }

    val isDark = LogedUser.isDarkMode
    val bgBack = if (isDark) Color(0xFF121214) else Color(0xFFF5F7FA)
    val bgCard = if (isDark) Color(0xFF1E1E24) else Color.White
    val txtPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val txtSecondary = if (isDark) Color(0xFF9E9EAE) else Color(0xFF5C5C5C)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración y Turnos", color = txtPrimary) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú", tint = txtPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDark) Color(0xFF1A1A1E) else MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            color = bgBack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Interruptor de Modo Oscuro
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Modo Oscuro",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = txtPrimary
                            )
                            Text(
                                text = "Cambia la paleta de colores de la interfaz",
                                style = MaterialTheme.typography.bodySmall,
                                color = txtSecondary
                            )
                        }
                        Switch(
                            checked = LogedUser.isDarkMode,
                            onCheckedChange = { LogedUser.isDarkMode = it }
                        )
                    }
                }

                // 2. Estado de Sesión y Horario
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Estado de Sesión y Horario",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = txtPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Usuario: ${if (LogedUser.logged) LogedUser.correo else "Sin sesión activa"}",
                            color = txtPrimary
                        )
                        Text(
                            text = "Hora del dispositivo: $horaActual ($diaActual)",
                            color = txtSecondary
                        )
                        if (LogedUser.logged) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (enTurno) "Jornada: Autorizada (En turno)" else "Jornada: Fuera de horario asignado",
                                color = if (enTurno) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 3. Política de Turnos
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Política de Turnos Institucionales",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = txtPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Turno Mañana (M): 07:00 a 15:00 hrs (Lun - Sáb)", style = MaterialTheme.typography.bodyMedium, color = txtSecondary)
                        Text("• Turno Tarde (T): 12:00 a 20:00 hrs (Lun - Sáb)", style = MaterialTheme.typography.bodyMedium, color = txtSecondary)
                        Text("• Domingos: Día libre (acceso restringido por RBAC)", style = MaterialTheme.typography.bodyMedium, color = txtSecondary)
                    }
                }

                // 4. Información del Sistema
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Información del Sistema",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = txtPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Aplicación: Gestión Móvil Funcionarios CMQ", style = MaterialTheme.typography.bodySmall, color = txtSecondary)
                        Text("Arquitectura: MVVM + Jetpack Compose + Control RBAC", style = MaterialTheme.typography.bodySmall, color = txtSecondary)
                        Text("Versión MVP: 1.0.0", style = MaterialTheme.typography.bodySmall, color = txtSecondary)
                    }
                }

                // 5. Botón de Cierre de Sesión al final
                if (LogedUser.logged) {
                    OutlinedButton(
                        onClick = {
                            LogedUser.logged = false
                            LogedUser.numrun = 0
                            LogedUser.dvrun = ""
                            LogedUser.nombre = ""
                            LogedUser.correo = ""
                            LogedUser.rol = Rol.Null
                            viewModel.navigateTo(Screen.Login)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cerrar Sesión Segura")
                    }
                }
            }
        }
    }
}