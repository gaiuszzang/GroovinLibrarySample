package io.groovin.librarysample.api.retrofit

import io.groovin.librarysample.api.data.RandomUserResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RandomUserRetrofitApi {
    @GET("api/")
    suspend fun getRandomUser(
        @Query("gender") gender: String?
    ): RandomUserResponse
}
