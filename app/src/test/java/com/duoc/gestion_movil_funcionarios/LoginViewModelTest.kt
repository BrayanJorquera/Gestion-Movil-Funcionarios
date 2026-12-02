package com.duoc.gestion_movil_funcionarios

import com.duoc.gestion_movil_funcionarios.repository.UsuarioRepository
import com.duoc.gestion_movil_funcionarios.repository.validatePassword
import com.duoc.gestion_movil_funcionarios.viewmodel.LoginViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest

class LoginViewModelTest : StringSpec({

    afterTest { unmockkAll() }

    "validarLogin debe fallar si correo y contraseña están vacíos" {
        runTest {
            val viewModel = LoginViewModel()
            val resultado = viewModel.validarLogin()

            resultado shouldBe false
            viewModel.estado.value.errores.correo shouldBe "Error: El correo no puede estar vacio"
            viewModel.estado.value.errores.contrasena shouldBe "Error: La contraseña no puede estar vacia"
        }
    }

    "validarLogin debe rechazar correos que no sean del dominio salud.cmq.cl" {
        runTest {
            val viewModel = LoginViewModel()
            viewModel.onCorreoChange("usuario@gmail.com")
            viewModel.onContrasenaChange("123456")

            val resultado = viewModel.validarLogin()

            resultado shouldBe false
            viewModel.estado.value.errores.correo shouldBe "Error: Solo se aceptan correo del dominio salud.cmq.cl"
        }
    }

    "validarLogin debe retornar true cuando el usuario está en turno y la clave es válida" {
        runTest {
            mockkObject(UsuarioRepository)
            mockkStatic("com.duoc.gestion_movil_funcionarios.repository.ContraseñaRepositoryKt")

            every { UsuarioRepository.usuarioExiste("Jefatura@salud.cmq.cl") } returns true
            every { UsuarioRepository.estaEnTurno("Jefatura@salud.cmq.cl", any(), any()) } returns true
            every { validatePassword("Jefatura@salud.cmq.cl", "claveValida") } returns true

            val viewModel = LoginViewModel()
            viewModel.onCorreoChange("Jefatura@salud.cmq.cl")
            viewModel.onContrasenaChange("claveValida")

            val resultado = viewModel.validarLogin()

            resultado shouldBe true
            viewModel.estado.value.errores.correo shouldBe null
            viewModel.estado.value.errores.contrasena shouldBe null
        }
    }
})