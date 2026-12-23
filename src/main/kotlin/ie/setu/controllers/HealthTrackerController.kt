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


object HealthTrackerController {

    val userDao = UserDAO()
    val activityDAO = ActivityDAO()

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
        val mapper = jacksonObjectMapper()
        val user = mapper.readValue<User>(ctx.body())
        val userId = userDao.save(user)
        if (userId != null) {
            user.id = userId
            ctx.json(user)
            ctx.status(201)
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
        val mapper = jacksonObjectMapper()
        val userUpdates = mapper.readValue<User>(ctx.body())
        if (userDao.update(userId, userUpdates) != 0)
            ctx.status(204)
        else
            ctx.status(404)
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

    fun getActivitiesByUserId(ctx: Context) {
        if (userDao.findById(ctx.pathParam("user-id").toInt()) != null) {
            val activities = activityDAO.findByUserId(ctx.pathParam("user-id").toInt())
            if (activities.isNotEmpty()) {
                ctx.json(activities)
                ctx.status(200)
            }
            else{
                ctx.status(404)
            }
        }
        else ctx.status(404)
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

}

