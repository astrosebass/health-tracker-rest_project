package ie.setu.config

import ie.setu.domain.db.Activities
import ie.setu.domain.db.Users
import io.github.oshai.kotlinlogging.KotlinLogging
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import java.nio.file.Files
import java.nio.file.Paths
import ie.setu.domain.db.LoginEvents
import ie.setu.domain.db.DatabaseProvider

class DbConfig {

    private val logger = KotlinLogging.logger {}
    private lateinit var dbConfig: Database

    fun getDbConnection(): Database {

        val rawHost = System.getenv("POSTGRESQL_HOST") ?: "localhost"
        val pgHost = rawHost.substringAfterLast("://")
        val pgPort = System.getenv("POSTGRESQL_SERVICE_PORT") ?: "5432"
        val pgDatabase = System.getenv("POSTGRESQL_DATABASE") ?: ""
        val pgUser = System.getenv("POSTGRESQL_USER") ?: "sa"
        val pgPassword = System.getenv("POSTGRESQL_PASSWORD") ?: ""

        try {

            if (pgHost == "localhost") {

                // Local development: persistent H2 database
                logger.info { "Using local persistent H2 instance for development." }

                Files.createDirectories(Paths.get("./data"))

                dbConfig = Database.connect(
                    url = "jdbc:h2:file:./data/healthtracker;DB_CLOSE_ON_EXIT=FALSE",
                    driver = "org.h2.Driver",
                    user = "sa",
                    password = ""
                )

            } else {

                // OpenShift: PostgreSQL database
                logger.info { "Using remote PostgreSQL instance." }

                val dbUrl = "jdbc:postgresql://$pgHost:$pgPort/$pgDatabase"

                dbConfig = Database.connect(
                    url = dbUrl,
                    driver = "org.postgresql.Driver",
                    user = pgUser,
                    password = pgPassword
                )

            }
            DatabaseProvider.database = dbConfig

            // Create tables if they don't already exist
            transaction(dbConfig) {
                SchemaUtils.create(Users, Activities, LoginEvents)

                exec("SELECT COUNT(*) FROM login_events")
                logger.info { "LOGIN_EVENTS table verified successfully." }

                exec("ALTER TABLE users ADD COLUMN IF NOT EXISTS calories_target INT DEFAULT 2000")

                exec("""
                    ALTER TABLE users
                    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            """.trimIndent())
            }

            // Create master administrator in both environments
            DatabaseSeeder.seedMasterAdministrator()

            // Create default accounts only in local development
            if (pgHost == "localhost") {
                DatabaseSeeder.seed()
            }

            // Generate test data in both development and demo environments
            TestDataSeeder.seed()

            logger.info {
                "DB Connected Successfully to $pgDatabase at $pgHost:$pgPort"
            }

        } catch (e: Exception) {
            logger.error(e) { "Error in DB Connection: ${e.message}" }
            throw e
        }

        return dbConfig
    }
}