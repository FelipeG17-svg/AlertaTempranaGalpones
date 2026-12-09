package com.example.alertatempranagalpones.data.remote

import com.example.alertatempranagalpones.data.model.LoginRequest
import com.example.alertatempranagalpones.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints de autenticación del microservicio propio (Spring Boot). */
interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): Response<Usuario>
}
