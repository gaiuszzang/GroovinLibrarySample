package io.groovin.librarysample.api.retrofit

import android.content.Context
import io.groovin.librarysample.api.NetworkClient
import io.groovin.librarysample.api.data.RegisterData
import io.groovin.librarysample.api.data.RegisterRequest
import io.groovin.librarysample.api.data.UserResult
import io.groovin.logmeow.interceptor.LogMeowInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitNetworkClient(context: Context) : NetworkClient {

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(LogMeowInterceptor(context))
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val randomUserApi: RandomUserRetrofitApi = Retrofit.Builder()
        .baseUrl("https://randomuser.me/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RandomUserRetrofitApi::class.java)

    private val registerApi: RegisterRetrofitApi = Retrofit.Builder()
        .baseUrl("https://api.restful-api.dev/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RegisterRetrofitApi::class.java)

    override suspend fun fetchUser(gender: String?): UserResult =
        randomUserApi.getRandomUser(gender).results.first()

    override suspend fun registerUser(user: UserResult) {
        registerApi.registerUser(
            RegisterRequest(
                name = "${user.name.first} ${user.name.last}",
                data = RegisterData(
                    email = user.email,
                    gender = user.gender,
                    nationality = user.nat
                )
            )
        )
    }
}
