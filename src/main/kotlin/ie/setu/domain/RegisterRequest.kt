package ie.setu.domain

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)