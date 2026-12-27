package ie.setu.config

import ie.setu.domain.Role
import ie.setu.domain.db.Activities
import ie.setu.domain.db.Users
import ie.setu.utils.PasswordUtils
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import kotlin.math.roundToInt
import kotlin.random.Random
import ie.setu.domain.db.DatabaseProvider

object TestDataSeeder {

    private data class ActivityType(
        val name: String,
        val minCaloriesPerMinute: Double,
        val maxCaloriesPerMinute: Double
    )

    private val activityTypes = listOf(
        ActivityType("Walking", 3.0, 5.0),
        ActivityType("Running", 8.0, 15.0),
        ActivityType("Cycling", 6.0, 12.0),
        ActivityType("Swimming", 7.0, 12.0),
        ActivityType("Hiking", 5.0, 9.0),
        ActivityType("Yoga", 2.0, 4.0),
        ActivityType("Pilates", 3.0, 5.0),
        ActivityType("Weight Training", 4.0, 8.0),
        ActivityType("HIIT", 10.0, 16.0),
        ActivityType("Rowing", 7.0, 12.0),
        ActivityType("Dancing", 5.0, 9.0),
        ActivityType("Boxing", 8.0, 13.0),
        ActivityType("Tennis", 6.0, 10.0),
        ActivityType("Basketball", 7.0, 11.0),
        ActivityType("Jump Rope", 10.0, 16.0)
    )
    private const val USER_COUNT = 1_000
    private const val TEST_PASSWORD = "TestUser123!"
    private const val GENERATED_EMAIL_PREFIX = "testuser"
    private const val GENERATED_EMAIL_SUFFIX = "@healthtracker.test"

    fun seed() {

        val random = Random.Default

        transaction(DatabaseProvider.database) {
            val existingTestUsers = Users
                .selectAll()
                .where {
                    Users.email like "$GENERATED_EMAIL_PREFIX%$GENERATED_EMAIL_SUFFIX"
                }
                .count()

            if (existingTestUsers > 0) {
                println("Test data already exists. Skipping generation.")
                return@transaction
            }

            val now = DateTime.now()

            val users = createTestUsers(random)

            users.forEach { (userId, createdAt) ->
                createActivities(userId, createdAt, now, random)
            }
        }

        println("Test data generated successfully.")
    }

    private fun createTestUsers(random: Random): List<Pair<Int, DateTime>>  {

        val passwordHash = PasswordUtils.hashPassword(TEST_PASSWORD)
        val users = mutableListOf<Pair<Int, DateTime>>()
        val now = DateTime.now()


            repeat(USER_COUNT) { index ->
                val userNumber = index + 1
                val createdAt = now.minusDays(random.nextInt(0, 91))

                val userId = Users.insert {
                    it[name] = "Test User $userNumber"
                    it[email] = "$GENERATED_EMAIL_PREFIX${userNumber.toString().padStart(4, '0')}$GENERATED_EMAIL_SUFFIX"
                    it[Users.passwordHash] = passwordHash
                    it[role] = Role.USER.name
                    it[caloriesTarget] = random.nextInt(1800, 2801)
                    it[Users.createdAt] = createdAt
                } get Users.id

                users.add(userId to createdAt)
            }


        return users
    }

    private fun createActivities(
        userId: Int,
        createdAt: DateTime,
        now: DateTime,
        random: Random
    ) {
        val daysSinceRegistration =
            (org.joda.time.Days.daysBetween(createdAt, now).days + 1)
                .coerceAtLeast(1)

        val weeks = kotlin.math.ceil(daysSinceRegistration / 7.0).toInt()
        val months = kotlin.math.ceil(daysSinceRegistration / 30.0).toInt()

        // Determine the user's activity frequency.
        val activityCount = when (random.nextInt(100)) {
            in 0..19 -> weeks * random.nextInt(4, 7)
            in 20..69 -> weeks * random.nextInt(2, 4)
            else -> months * random.nextInt(1, 4)
        }.coerceAtMost(daysSinceRegistration)

        // Select different days for each activity.
        val selectedDays = mutableSetOf<Int>()

        while (selectedDays.size < activityCount) {
            selectedDays.add(random.nextInt(daysSinceRegistration))
        }

        selectedDays.forEach { dayOffset ->
            val activityType = activityTypes.random(random)
            val duration = random.nextInt(20, 91).toDouble()

            // Approximately 6% of activities will be outliers.
            val isOutlier = random.nextInt(100) < 6

            val caloriesPerMinute = if (isOutlier) {
                if (random.nextBoolean()) {
                    activityType.minCaloriesPerMinute *
                            random.nextDouble(0.35, 0.60)
                } else {
                    activityType.maxCaloriesPerMinute *
                            random.nextDouble(1.6, 2.0)
                }
            } else {
                random.nextDouble(
                    activityType.minCaloriesPerMinute,
                    activityType.maxCaloriesPerMinute
                )
            }

            val calories = (duration * caloriesPerMinute).roundToInt()

            val proposedStart = createdAt.plusDays(dayOffset).withTime(
                random.nextInt(6, 22),
                random.nextInt(0, 60),
                0,
                0
            )

            val started = if (proposedStart.isAfter(now)) now else proposedStart

                Activities.insert {
                    it[description] = activityType.name
                    it[Activities.duration] = duration
                    it[Activities.calories] = calories
                    it[Activities.started] = started
                    it[Activities.userId] = userId
                }

        }
    }
}