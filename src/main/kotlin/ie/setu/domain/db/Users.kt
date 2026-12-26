package ie.setu.domain.db
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

// SRP - Responsibility is to manage one user.
//       Database wise, this is the table object.

object Users : Table("users") {

    val id = integer("id").autoIncrement()
    val name = varchar("name", 100)
    val email = varchar("email", 255)
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 20)
    val caloriesTarget = integer("calories_target").default(2000)
    val createdAt = datetime("created_at")

    override val primaryKey = PrimaryKey(id, name = "PK_Users_Id")
}