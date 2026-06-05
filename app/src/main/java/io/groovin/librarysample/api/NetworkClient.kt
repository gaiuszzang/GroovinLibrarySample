package io.groovin.librarysample.api

import io.groovin.librarysample.api.data.UserResult

interface NetworkClient {
    suspend fun fetchUser(gender: String?): UserResult
    suspend fun registerUser(user: UserResult)
}
