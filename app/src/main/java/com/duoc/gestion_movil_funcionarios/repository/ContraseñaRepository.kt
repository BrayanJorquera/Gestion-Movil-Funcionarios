package com.duoc.gestion_movil_funcionarios.repository
import org.duoc.hashPasword

//En una clase aparte para simular la llama a una API
private val hashList: Map<String, String> = mapOf(  "Funcionario_M@salud.cmq.cl" to """5pIxNJqZML]6s""",
                                                    "Funcionario_T@salud.cmq.cl" to """*k@;DEOV~y\R""",
                                                    "Administrativo_M@salud.cmq.cl" to """B>lAInYubSNQUVq""",
                                                    "Administrativo_T@salud.cmq.cl" to """aW:f?_PJIZRdXE""",
                                                    "Jefatura@salud.cmq.cl" to """jdC7rPEi""",
                                                    "RRHH@salud.cmq.cl" to """`NCr""",
                                                    "Administrador@salud.cmq.cl" to """NUSJkadyV6L@^""",
                                                    "AreaTIC@salud.cmq.cl" to  """mwWhM.n""",
                                                    "Supervisor@salud.cmq.cl" to """Ec`>~Lksl""")

fun validatePassword(correo: String, contrasena: String): Boolean {
    val hashGuardado = hashList.entries.find { it.key.equals(correo, ignoreCase = true) }?.value
    return hashGuardado != null && hashGuardado == hashPasword(correo, contrasena)
}