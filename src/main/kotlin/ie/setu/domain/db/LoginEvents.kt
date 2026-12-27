package ie.setu.domain.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

object LoginEvents : Table("login_events") {

    val id = integer("id").autoIncrement()
    val userId = integer("user_id")
        .references(Users.id, onDelete = ReferenceOption.CASCADE)
    val loggedAt = datetime("logged_at")

    override val primaryKey = PrimaryKey(id, name = "PK_LoginEvents_Id")
}