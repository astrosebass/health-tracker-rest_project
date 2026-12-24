package ie.setu.config

import ie.setu.domain.Role
import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.PasswordUtils

object DatabaseSeeder {

    private val userDAO = UserDAO()

    fun seed() {

        val adminEmail = "admin@healthtracker.com"
        val userEmail = "user@healthtracker.com"

        if (userDAO.findByEmail(adminEmail) == null) {
            userDAO.save(
                User(
                    id = 0,
                    name = "Admin",
                    email = adminEmail,
                    passwordHash = PasswordUtils.hashPassword(
                        System.getenv("ADMIN_TEST_PASSWORD") ?: "Admin123!"
                    ),
                    role = Role.ADMINISTRATOR
                )
            )
            println("Default administrator created.")
        }

        if (userDAO.findByEmail(userEmail) == null) {
            userDAO.save(
                User(
                    id = 0,
                    name = "Test User",
                    email = userEmail,
                    passwordHash = PasswordUtils.hashPassword(
                        System.getenv("USER_TEST_PASSWORD") ?: "User123!"
                    ),
                    role = Role.USER
                )
            )
            println("Default test user created.")
        }
    }
}