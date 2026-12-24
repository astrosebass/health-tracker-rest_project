package ie.setu.domain

enum class Role {
    ADMINISTRATOR,
    USER
}

data class User (var id: Int,
                 var name:String,
                 var email:String,
                 var passwordHash: String,
                 var role: Role,
                 var caloriesTarget: Int = 2000)