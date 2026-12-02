package com.duoc.gestion_movil_funcionarios

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.duoc.gestion_movil_funcionarios.model.Rol

object LogedUser {
    var logged by mutableStateOf(false)
    var numrun by mutableStateOf(0)
    var dvrun by mutableStateOf("")
    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var rol by mutableStateOf<Rol>(Rol.Null)
    var isDarkMode by mutableStateOf(false) // Toggle para Modo Oscuro
}