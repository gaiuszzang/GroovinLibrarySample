package io.groovin.librarysample.api.retrofit

import io.groovin.librarysample.api.data.RegisterRequest
import io.groovin.librarysample.api.data.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface RegisterRetrofitApi {
    @POST("objects")
    suspend fun registerUser(@Body request: RegisterRequest): RegisterResponse
}
