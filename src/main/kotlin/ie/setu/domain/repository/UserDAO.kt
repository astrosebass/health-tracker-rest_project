package ie.setu.domain.repository
import ie.setu.domain.User
import ie.setu.domain.db.Users
import ie.setu.utils.mapToUser
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.select


class UserDAO {

    fun getAll(): ArrayList<User> {
        val userList: ArrayList<User> = arrayListOf()
        transaction {
            Users.selectAll().map {
                userList.add(mapToUser(it)) }
        }
        return userList
    }

    fun findById(id: Int): User?{
        return transaction {
            Users.selectAll().where { Users.id eq id }
                .map{mapToUser(it)}
                .firstOrNull()
        }
    }
    fun save(user: User) : Int?{
        return transaction {
            Users.insert {
                it[name] = user.name
                it[email] = user.email
                it[passwordHash] = user.passwordHash
                it[role] = user.role.name
                it[caloriesTarget] = user.caloriesTarget
                it[createdAt] = user.createdAt
            } get Users.id
        }
    }
    fun findByEmail(email: String) :User?{
        return transaction {
            Users.selectAll().where { Users.email eq email }
                .map{mapToUser(it)}
                .firstOrNull()
        }
    }

    fun delete(id: Int):Int{
        return transaction{
            Users.deleteWhere{ Users.id eq id }
        }
    }

    fun update(id: Int, user: User): Int{
        return transaction {
            Users.update ({
                Users.id eq id}) {
                it[name] = user.name
                it[email] = user.email
                it[passwordHash] = user.passwordHash
                it[role] = user.role.name
                it[caloriesTarget] = user.caloriesTarget
            }
        }
    }
    fun getUsersCreatedByDate(period: String): List<ie.setu.domain.StatisticsPoint> {
        return transaction {
            Users
                .select(Users.createdAt)
                .map {
                    val date = it[Users.createdAt]

                    when (period.lowercase()) {
                        "weekly" -> date.withDayOfWeek(1).toString("yyyy-MM-dd")
                        "monthly" -> date.toString("yyyy-MM")
                        else -> date.toString("yyyy-MM-dd")
                    }
                }
                .groupingBy { it }
                .eachCount()
                .map { (date, count) ->
                    ie.setu.domain.StatisticsPoint(date, count)
                }
                .sortedBy { it.date }
        }
    }


}