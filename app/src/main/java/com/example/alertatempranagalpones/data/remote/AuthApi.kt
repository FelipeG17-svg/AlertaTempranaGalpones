package com.example.alertatempranagalpones.data.remote

import com.example.alertatempranagalpones.data.model.LoginRequest
import com.example.alertatempranagalpones.data.model.RecuperarRequest
import com.example.alertatempranagalpones.data.model.RecuperarRespuesta
import com.example.alertatempranagalpones.data.model.RegistroRequest
import com.example.alertatempranagalpones.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints de autenticación del microservicio propio (Spring Boot). */
interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): Response<Usuario>

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): Response<Usuario>

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): Response<RecuperarRespuesta>
}
