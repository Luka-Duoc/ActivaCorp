package com.example.activacorp.data.local.seed

import com.example.activacorp.data.local.entity.UsuarioEntity
import com.example.activacorp.model.enums.RolUsuario

object UsuarioSeed {

    val listaUsuario = listOf(
        UsuarioEntity(
            id = 1L,
            nombre = "Ignacio Battistoni",
            correo = "ignacio@supervisor.cl",
            clave = "123456",
            rol = RolUsuario.SUPERVISOR.name,
            activo = true
        ),
        UsuarioEntity(
            id = 2L,
            nombre = "Camila Soto",
            correo = "camila@ejecutivo.cl",
            clave = "123456",
            rol = RolUsuario.EJECUTIVO.name,
            activo = true
        ),
        UsuarioEntity(
            id = 3L,
            nombre = "Cristopher",
            correo = "cris@marketing.cl",
            clave = "123456",
            rol = RolUsuario.MARKETING.name,
            activo = true
        )
    )
}