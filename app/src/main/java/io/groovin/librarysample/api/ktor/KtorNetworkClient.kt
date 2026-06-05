package io.groovin.librarysample.api.ktor

import android.content.Context
import io.groovin.librarysample.api.NetworkClient
import io.groovin.librarysample.api.data.RandomUserResponse
import io.groovin.librarysample.api.data.RegisterData
import io.groovin.librarysample.api.data.RegisterRequest
import io.groovin.librarysample.api.data.UserResult
import io.groovin.logmeow.interceptor.LogMeowPlugin
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson

class KtorNetworkClient(context: Context) : NetworkClient {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson()
        }
        install(LogMeowPlugin) {
            this.context = context
        }
    }

    override suspend fun fetchUser(gender: String?): UserResult {
        val response: RandomUserResponse = client.get("https://randomuser.me/api/") {
            if (gender != null) parameter("gender", gender)
        }.body()
        return response.results.first()
    }

    override suspend fun registerUser(user: UserResult) {
        client.post("https://api.restful-api.dev/objects") {
            contentType(ContentType.Application.Json)
            setBody(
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
}
