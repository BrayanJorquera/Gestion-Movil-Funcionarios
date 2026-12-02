package com.duoc.gestion_movil_funcionarios.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.duoc.gestion_movil_funcionarios.LogedUser
import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.viewmodel.MainViewModel
import com.duoc.gestion_movil_funcionarios.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    onOpenDrawer: () -> Unit
) {
    val items = listOf(Screen.Home, Screen.Profile)
    var selectedItem by remember { mutableStateOf(1) }

    // Definición de colores dinámicos para el modo oscuro/claro
    val isDark = LogedUser.isDarkMode
    val bgBack = if (isDark) Color(0xFF121214) else Color(0xFFF5F7FA)
    val bgCard = if (isDark) Color(0xFF1E1E24) else Color.White
    val txtPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val txtSecondary = if (isDark) Color(0xFF9E9EAE) else Color(0xFF5C5C5C)
    val tintPrimary = if (isDark) Color(0xFF3B82F6) else Color(0xFF1E88E5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", color = txtPrimary) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú", tint = txtPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { LogedUser.isDarkMode = !LogedUser.isDarkMode }) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                            contentDescription = "Cambiar tema",
                            tint = txtPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDark) Color(0xFF1A1A1E) else MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (isDark) Color(0xFF1A1A1E) else MaterialTheme.colorScheme.surface
            ) {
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
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            color = bgBack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Avatar con estilo Facebook / Default
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF2C2C35) else Color(0xFFE5E7EB))
                        .border(3.dp, tintPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Foto de perfil",
                        tint = if (isDark) Color(0xFF9CA3AF) else Color(0xFF9BA3AF),
                        modifier = Modifier.size(75.dp)
                    )
                }

                Text(
                    text = "Perfil de Usuario",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = txtPrimary
                )

                // Card de Información
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Nombre:", color = txtSecondary, fontWeight = FontWeight.Medium)
                            Text(
                                if (LogedUser.logged) LogedUser.nombre else "Usuario Invitado",
                                color = txtPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("RUN:", color = txtSecondary, fontWeight = FontWeight.Medium)
                            Text(
                                if (LogedUser.logged) "${LogedUser.numrun}-${LogedUser.dvrun}" else "-",
                                color = txtPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Correo:", color = txtSecondary, fontWeight = FontWeight.Medium)
                            Text(
                                if (LogedUser.logged) LogedUser.correo else "Sin sesión",
                                color = txtPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rol:", color = txtSecondary, fontWeight = FontWeight.Medium)
                            val rolLegible = when (LogedUser.rol) {
                                Rol.FuncionarioSalud -> "Funcionario de Salud"
                                Rol.PersonalAdministrativo -> "Personal Administrativo"
                                Rol.JefaturaCentro -> "Jefatura del Centro"
                                Rol.RecursosHumanos -> "Recursos Humanos"
                                Rol.AdministradorSistema -> "Administrador del Sistema"
                                Rol.AreaTICiberseguridad -> "TI y Ciberseguridad"
                                Rol.SupervisorInstitucional -> "Supervisor Institucional"
                                else -> "Ninguno"
                            }
                            Text(rolLegible, color = tintPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (LogedUser.logged) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = tintPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            "Ir a mi Panel de Gestión",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}