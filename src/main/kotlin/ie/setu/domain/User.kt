package ie.setu.domain

import org.joda.time.DateTime


enum class Role {
    ADMINISTRATOR,
    USER
}

data class User (var id: Int,
                 var name:String,
                 var email:String,
                 var passwordHash: String,
                 var role: Role,
                 var caloriesTarget: Int = 2000,
                 var createdAt: DateTime = DateTime.now())