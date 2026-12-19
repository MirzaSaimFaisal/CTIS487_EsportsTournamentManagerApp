package com.example.ctis487_esportstournamentmanagerapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ctis487_esportstournamentmanagerapp.classes.*
import com.example.ctis487_esportstournamentmanagerapp.dao.*

@Database(
    entities = [
        Team::class,
        Player::class,
        Tournament::class,
        Match::class,
        TournamentTeam::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun teamDAO() : TeamDAO
    abstract fun playerDAO(): PlayerDAO
    abstract fun tournamentDAO(): TournamentDAO
    abstract fun matchDAO(): MatchDAO
    abstract fun tournamentTeamDAO(): TournamentTeamDAO

    companion object{
        var DB: AppDatabase? = null

        fun getDB(context: Context): AppDatabase {
            if (DB == null) {

                DB = Room.databaseBuilder( // creates our database
                    context,
                    AppDatabase::class.java, // the database class
                    "EsportManagerDB" // the database name
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
            }

            return DB!!
        }
    }
}