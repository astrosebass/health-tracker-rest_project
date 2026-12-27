package ie.setu.domain.repository

import ie.setu.domain.StatisticsPoint
import org.jetbrains.exposed.sql.select

import ie.setu.domain.db.LoginEvents
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import ie.setu.domain.db.DatabaseProvider

class LoginEventDAO {

    fun save(userId: Int) {
        transaction(DatabaseProvider.database) {

            LoginEvents.insert {
                it[LoginEvents.userId] = userId
                it[LoginEvents.loggedAt] = DateTime.now()
            }
        }
    }
    fun getLoginsByPeriod(period: String): List<StatisticsPoint> {
        return transaction(DatabaseProvider.database) {
            LoginEvents
                .select(LoginEvents.loggedAt)
                .map {
                    val date = it[LoginEvents.loggedAt]

                    when (period.lowercase()) {
                        "weekly" -> date.withDayOfWeek(1).toString("yyyy-MM-dd")
                        "monthly" -> date.toString("yyyy-MM")
                        else -> date.toString("yyyy-MM-dd")
                    }
                }
                .groupingBy { it }
                .eachCount()
                .map { (date, count) ->
                    StatisticsPoint(date, count)
                }
                .sortedBy { it.date }
        }
    }
}