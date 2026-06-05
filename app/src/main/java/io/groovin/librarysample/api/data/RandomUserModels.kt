package io.groovin.librarysample.api.data

data class RandomUserResponse(
    val results: List<UserResult>,
    val info: ResponseInfo
)

data class UserResult(
    val gender: String,
    val name: Name,
    val location: Location,
    val email: String,
    val dob: Dob,
    val registered: Registered,
    val phone: String,
    val cell: String,
    val picture: Picture,
    val nat: String
)

data class Name(
    val title: String,
    val first: String,
    val last: String
)

data class Location(
    val street: Street,
    val city: String,
    val state: String,
    val country: String,
    val postcode: String
)

data class Street(
    val number: Int,
    val name: String
)

data class Dob(
    val date: String,
    val age: Int
)

data class Registered(
    val date: String,
    val age: Int
)

data class Picture(
    val large: String,
    val medium: String,
    val thumbnail: String
)

data class ResponseInfo(
    val seed: String,
    val results: Int,
    val page: Int,
    val version: String
)
