package ie.setu.controllers
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.joda.JodaModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import ie.setu.domain.Activity
import ie.setu.domain.User
import ie.setu.domain.repository.ActivityDAO
import ie.setu.domain.repository.UserDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.joda.time.DateTime
import ie.setu.domain.RegisterRequest
import ie.setu.domain.Role
import ie.setu.utils.PasswordUtils
import ie.setu.domain.repository.LoginEventDAO


object HealthTrackerController {

    val userDao = UserDAO()
    val activityDAO = ActivityDAO()
    val loginEventDAO = LoginEventDAO()

    fun getAllUsers(ctx: Context) {
        val users = userDao.getAll()
        if (users.size != 0) {
            ctx.status(200)
        }
        else{
            ctx.status(404)
        }
        ctx.json(users)
    }

    fun getUserByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            ctx.json(user)
            ctx.status(200)
        }
        else {
            ctx.status(404)
        }
    }

    fun addUser(ctx: Context) {
        try {
            val mapper = jacksonObjectMapper()
            val request = mapper.readValue<Map<String, String>>(ctx.body())

            val name = request["name"]?.trim()
            val email = request["email"]?.trim()
            val password = request["password"]
            val role = request["role"]?.let { Role.valueOf(it) }

            if (name.isNullOrBlank() ||
                email.isNullOrBlank() ||
                password.isNullOrBlank() ||
                role == null
            ) {
                ctx.status(400).json(mapOf("error" to "All fields are required."))
                return
            }

            if (userDao.findByEmail(email) != null) {
                ctx.status(409).json(mapOf("error" to "Email already registered."))
                return
            }

            val user = User(
                id = 0,
                name = name,
                email = email,
                passwordHash = PasswordUtils.hashPassword(password),
                role = role,
                caloriesTarget = 2000
            )

            val userId = userDao.save(user)

            if (userId != null) {
                user.id = userId
                ctx.status(201).json(
                    mapOf(
                        "id" to user.id,
                        "name" to user.name,
                        "email" to user.email,
                        "role" to user.role.name
                    )
                )
            } else {
                ctx.status(500)
            }
        } catch (e: Exception) {
            ctx.status(400).json(mapOf("error" to "Invalid user data."))
        }
    }

    fun getUserByEmail(ctx: Context) {
        val email = ctx.pathParam("user-email")
        val user = userDao.findByEmail(email)
        if (user != null) {
            ctx.json(user)
            ctx.status(200)
        }
        else{
            ctx.status(404)
        }
    }

    fun deleteUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        if (userDao.delete(userId) != 0)
            ctx.status(204)
        else
            ctx.status(404)
    }

    fun updateUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val existingUser = userDao.findById(userId)

        if (existingUser == null) {
            ctx.status(404)
            return
        }

        val mapper = jacksonObjectMapper()
        val updates = mapper.readValue<Map<String, String>>(ctx.body())

        val updatedUser = existingUser.copy(
            name = updates["name"] ?: existingUser.name,
            email = updates["email"] ?: existingUser.email,
            caloriesTarget = updates["caloriesTarget"]?.toIntOrNull()?: existingUser.caloriesTarget
        )

        if (userDao.update(userId, updatedUser) != 0) {
            ctx.status(204)
        } else {
            ctx.status(404)
        }
    }

    //--------------------------------------------------------------
    // ActivityDAO specifics
    //-------------------------------------------------------------

    fun getAllActivities(ctx: Context) {
        val activities = activityDAO.getAll()
        if (activities.isNotEmpty()) {
            ctx.status(200)
        }
        else{
            ctx.status(404)
        }
        ctx.json(activities)
    }


    private fun getStatisticsPeriod(ctx: Context): String {
        val period = ctx.queryParam("period")?.lowercase() ?: "daily"

        if (period !in listOf("daily", "weekly", "monthly")) {
            throw IllegalArgumentException("Invalid statistics period")
        }

        return period
    }

    fun getUserStatistics(ctx: Context) {
        if (!isAdmin(ctx)) {
            ctx.status(403).json(mapOf("message" to "Administrator access required"))
            return
        }

        ctx.json(userDao.getUsersCreatedByDate(getStatisticsPeriod(ctx)))
    }

    fun getActivityStatistics(ctx: Context) {
        if (!isAdmin(ctx)) {
            ctx.status(403).json(mapOf("message" to "Administrator access required"))
            return
        }

        ctx.json(activityDAO.getActivitiesCreatedByDate(getStatisticsPeriod(ctx)))
    }

    fun getLoginStatistics(ctx: Context) {
        if (!isAdmin(ctx)) {
            ctx.status(403).json(mapOf("message" to "Administrator access required"))
            return
        }

        ctx.json(loginEventDAO.getLoginsByPeriod(getStatisticsPeriod(ctx)))
    }

    fun getStatisticsTotals(ctx: Context) {
        if (!isAdmin(ctx)) {
            ctx.status(403).json(mapOf("message" to "Administrator access required"))
            return
        }

        ctx.json(
            mapOf(
                "totalUsers" to userDao.getAll().size,
                "totalActivities" to activityDAO.getAll().size
            )
        )
    }

    fun getActivitiesByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDao.findById(userId)

        if (user == null) {
            ctx.status(404)
            return
        }

        val activities = activityDAO.findByUserId(userId)

        ctx.status(200).json(activities)
    }

    fun addActivity(ctx: Context) {
        val activity : Activity = jsonToObject(ctx.body())
        val userId = userDao.findById(activity.userId)
        if (userId != null) {
            val activityId = activityDAO.save(activity)
            activity.id = activityId
            ctx.json(activity)
            ctx.status(201)

        }
        else{
            ctx.status(404)
        }
    }

    fun deleteActivitiesByUserId(ctx: Context) {
        if (activityDAO.deleteAllByUserId(
                ctx.pathParam("user-id").toInt()
            ) != 0
        ) {
            ctx.status(204)
        } else {
            ctx.status(404)
        }
    }

    fun deleteSpecificActivity(ctx: Context) {
        if (activityDAO.deleteSpecificActivity(
                ctx.pathParam("activities-id").toInt()
            ) != 0
        ) {
            ctx.status(204)
        } else {
            ctx.status(404)
        }
    }



    fun updateActivity(ctx: Context) {
        val activity: Activity = jsonToObject(ctx.body())

        if (activityDAO.update(
                id = ctx.pathParam("activities-id").toInt(),
                activity = activity
            ) != 0
        ) {
            ctx.status(204)
        } else {
            ctx.status(404)
        }
    }


    fun getActivityById(ctx: Context) {
        val activity = activityDAO.findByActivityId((ctx.pathParam("activities-id").toInt()))
        if (activity != null){
            ctx.json(activity)
            ctx.status(200)
        }
        else{
            ctx.status(404)
        }
    }
    fun getActivitySuggestions(ctx: Context) {
        val query = ctx.queryParam("query") ?: ""

        if (query.isBlank()) {
            ctx.json(emptyList<ie.setu.domain.ActivitySuggestion>())
            ctx.status(200)
            return
        }

        val suggestions = activityDAO.getActivitySuggestions(query)

        ctx.json(suggestions)
        ctx.status(200)
    }
    fun registerUser(ctx: Context) {
        val mapper = jacksonObjectMapper()
        val request = mapper.readValue<RegisterRequest>(ctx.body())

        val name = request.name.trim()
        val email = request.email.trim().lowercase()
        val password = request.password

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            ctx.status(400).json(mapOf("message" to "All fields are required"))
            return
        }

        if (userDao.findByEmail(email) != null) {
            ctx.status(409).json(mapOf("message" to "Email is already registered"))
            return
        }

        val newUser = User(
            id = 0,
            name = name,
            email = email,
            passwordHash = PasswordUtils.hashPassword(password),
            role = Role.USER
        )

        val userId = userDao.save(newUser)

        if (userId != null) {
            ctx.status(201).json(
                mapOf("message" to "Account created successfully")
            )
        } else {
            ctx.status(500).json(
                mapOf("message" to "Could not create account")
            )
        }
    }
    fun loginUser(ctx: Context) {
        val mapper = jacksonObjectMapper()
        val request = mapper.readValue<Map<String, String>>(ctx.body())

        val email = request["email"]?.trim()?.lowercase() ?: ""
        val password = request["password"] ?: ""

        if (email.isBlank() || password.isBlank()) {
            ctx.status(400).json(
                mapOf("message" to "Email and password are required")
            )
            return
        }

        val user = userDao.findByEmail(email)

        if (user == null || !PasswordUtils.checkPassword(password, user.passwordHash)) {
            ctx.status(401).json(
                mapOf("message" to "Invalid email or password")
            )
            return
        }

        loginEventDAO.save(user.id)
        ctx.sessionAttribute("userId", user.id)
        ctx.sessionAttribute("userRole", user.role.name)


        val redirectUrl = when (user.role) {
            Role.ADMINISTRATOR -> "/admin"
            Role.USER -> "/users/me"
        }

        ctx.json(mapOf("redirectUrl" to redirectUrl))
    }
    fun isLoggedIn(ctx: Context): Boolean {
        return ctx.sessionAttribute<Int>("userId") != null
    }

    fun isAdmin(ctx: Context): Boolean {
        return ctx.sessionAttribute<String>("userRole") == Role.ADMINISTRATOR.name
    }
    fun logoutUser(ctx: Context) {
        ctx.req().getSession(false)?.invalidate()
        ctx.status(200).json(
            mapOf("message" to "Logged out successfully")
        )
    }
    fun getLoggedInUser(ctx: Context) {
        val userId = ctx.sessionAttribute<Int>("userId")

        if (userId == null) {
            ctx.status(401).json(
                mapOf("message" to "You must be logged in")
            )
            return
        }

        val user = userDao.findById(userId)

        if (user == null) {
            ctx.status(404).json(
                mapOf("message" to "User not found")
            )
            return
        }

        ctx.json(
            mapOf(
                "id" to user.id,
                "name" to user.name,
                "email" to user.email,
                "role" to user.role.name,
                "caloriesTarget" to user.caloriesTarget,
                "createdAt" to user.createdAt
            )
        )
    }

}

