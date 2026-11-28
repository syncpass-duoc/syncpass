package com.example.syncpass.data.remote.dto

import com.example.syncpass.data.remote.dto.LoginRequest
import com.example.syncpass.data.remote.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface RegistroApi {

    @POST("api/autenticacion/registro")
    suspend fun registrar(@Body request: LoginRequest) : Response<LoginResponse>

    @POST("api/autenticacion/login")
    suspend fun iniciarSesion(@Body request: LoginRequest) : Response<LoginResponse>

}