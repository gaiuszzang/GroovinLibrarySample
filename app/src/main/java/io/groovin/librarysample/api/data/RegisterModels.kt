package io.groovin.librarysample.api.data

data class RegisterRequest(
    val name: String,
    val data: RegisterData
)

data class RegisterData(
    val email: String,
    val gender: String,
    val nationality: String
)

data class RegisterResponse(
    val id: String,
    val name: String,
    val data: RegisterData?
)
