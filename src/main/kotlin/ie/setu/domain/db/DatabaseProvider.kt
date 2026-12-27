package ie.setu.domain.db

import org.jetbrains.exposed.sql.Database

object DatabaseProvider {
    lateinit var database: Database
}