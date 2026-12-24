package ie.setu.config

import ie.setu.domain.Role
import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.PasswordUtils
import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import org.joda.time.DateTime

object DatabaseSeeder {

    private val activityDAO = ActivityDAO()
    private val userDAO = UserDAO()

    fun seed() {

        val adminEmail = "admin@healthtracker.com"
        val userEmail = "user1@healthtracker.com"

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
            val userId = userDAO.save(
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

            if (userId != null) {
                val activities = listOf(
                    Activity(0, "Running", 30.0, 200, DateTime.now().minusDays(0), userId),
                    Activity(0, "Running", 60.0, 400, DateTime.now().minusDays(0), userId),
                    Activity(0, "Running", 80.0, 533, DateTime.now().minusDays(0), userId),
                    Activity(0, "Running", 120.0, 800, DateTime.now().minusDays(0), userId)
                )

                activities.forEach { activityDAO.save(it) }

                println("Default test user created with 4 activities.")
            }
        }
    }
}