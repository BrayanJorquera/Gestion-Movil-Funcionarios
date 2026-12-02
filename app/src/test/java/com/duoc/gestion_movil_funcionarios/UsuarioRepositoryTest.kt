package com.duoc.gestion_movil_funcionarios

import com.duoc.gestion_movil_funcionarios.model.Rol
import com.duoc.gestion_movil_funcionarios.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import java.time.LocalTime

class UsuarioRepositoryTest : StringSpec({

    "usuarioExiste debe retornar true para un correo registrado ignorando mayúsculas" {
        UsuarioRepository.usuarioExiste("funcionario_m@salud.cmq.cl") shouldBe true
        UsuarioRepository.usuarioExiste("noexiste@salud.cmq.cl") shouldBe false
    }

    "obtenerUsuarioPorCorreo debe retornar el usuario con su rol correcto" {
        val usuario = UsuarioRepository.obtenerUsuarioPorCorreo("Jefatura@salud.cmq.cl")
        usuario?.nombre shouldBe "Jefatura"
        usuario?.rol shouldBe Rol.JefaturaCentro
    }

    "estaEnTurno debe retornar true en horario laboral y false fuera de turno o domingo" {
        val correoManana = "Funcionario_M@salud.cmq.cl" // Turno 07:00 a 15:00, Lun-Sab

        UsuarioRepository.estaEnTurno(correoManana, DayOfWeek.MONDAY, LocalTime.of(10, 0)) shouldBe true
        UsuarioRepository.estaEnTurno(correoManana, DayOfWeek.MONDAY, LocalTime.of(18, 0)) shouldBe false
        UsuarioRepository.estaEnTurno(correoManana, DayOfWeek.SUNDAY, LocalTime.of(10, 0)) shouldBe false
    }
})