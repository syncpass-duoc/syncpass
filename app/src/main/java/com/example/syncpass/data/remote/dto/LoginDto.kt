package com.example.syncpass.data.remote.dto

import com.example.syncpass.domain.model.TipoParticipante

data class LoginRequest(
    val nombreUsuario: String,
    val contrasena: String,
    val rol: TipoParticipante
)

data class LoginResponse(
    val id: Long,
    val nombreUsuario: String,
    val rol: TipoParticipante
)