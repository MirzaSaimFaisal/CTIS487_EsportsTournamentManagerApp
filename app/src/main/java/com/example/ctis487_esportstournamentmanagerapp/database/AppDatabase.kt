package com.example.ctis487_esportstournamentmanagerapp.database

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ctis487_esportstournamentmanagerapp.data.*
import com.example.ctis487_esportstournamentmanagerapp.dao.*

@Database(
    entities = [
        Team::class,
        Player::class,
        Tournament::class,
        Match::class,
        TournamentTeam::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun teamDAO() : TeamDAO
    abstract fun playerDAO(): PlayerDAO
    abstract fun tournamentDAO(): TournamentDAO
    abstract fun matchDAO(): MatchDAO
    abstract fun tournamentTeamDAO(): TournamentTeamDAO

    @Synchronized
    fun deleteTeam(context: Context, team: Team) {
        context.getSharedPreferences("deleted", Context.MODE_PRIVATE).edit()
            .putBoolean("team" + team.teamId, true).apply()
        runInTransaction {
            playerDAO().removePlayersFromTeam(team.teamId)
            tournamentTeamDAO().unregisterTeamFromAllTournaments(team.teamId)
            teamDAO().deleteTeam(team)
        }
    }

    @Synchronized
    fun deleteMatch(context: Context, match: Match) {
        context.getSharedPreferences("deleted", Context.MODE_PRIVATE).edit()
            .putBoolean("match" + match.matchId, true).apply()
        matchDAO().deleteMatch(match)
    }

    @Synchronized
    fun deleteTournament(context: Context, tournament: Tournament) {
        val id = tournament.tournamentId
        context.getSharedPreferences("deleted", Context.MODE_PRIVATE).edit()
            .putBoolean("tournament" + id, true).apply()
        runInTransaction {
            matchDAO().deleteMatchesByTournament(id)
            tournamentTeamDAO().unregisterAllTeamsFromTournament(id)
            tournamentDAO().deleteTournament(tournament)
        }
    }

    // Both the Fetch button and the worker use the same API data.
    @Synchronized
    fun saveData(context: Context, data: AllData) {
        val deleted = context.getSharedPreferences("deleted", Context.MODE_PRIVATE)
        val teams = data.teams.filter { !deleted.getBoolean("team" + it.teamId, false) }
        val players = data.players.filter {
            !deleted.getBoolean("player" + it.playerId, false) &&
                !deleted.getBoolean("team" + it.teamId, false)
        }

        teamDAO().insertTeams(teams)
        playerDAO().insertPlayers(players)
        // Existing rows are skipped by INSERT IGNORE. Fill only missing images.
        for (team in teams) {
            if (team.img.isNotBlank()) teamDAO().fillMissingLogo(team.teamId, team.teamName, team.img)
        }
        for (player in players) {
            if (player.img.isNotBlank()) playerDAO().fillMissingPhoto(player.playerId, player.gamerTag, player.img)
        }
        val tournaments = data.tournaments.filter { !deleted.getBoolean("tournament" + it.tournamentId, false) }
        val matches = data.matches.filter {
            !deleted.getBoolean("match" + it.matchId, false) &&
                !deleted.getBoolean("tournament" + it.tournamentId, false)
        }
        tournamentDAO().insertTournaments(tournaments)
        matchDAO().insertMatches(matches)

        for (match in matches) {
            val saved = matchDAO().getMatchById(match.matchId) ?: continue
            if (saved.tournamentId != match.tournamentId || saved.teamAId != match.teamAId ||
                saved.teamBId != match.teamBId) continue
            if (saved.status != "Completed" && saved != match) matchDAO().updateMatch(match)

            val tournament = tournamentDAO().getTournamentById(match.tournamentId) ?: continue
            val registered = tournamentTeamDAO().registeredIds(match.tournamentId).toMutableList()
            for (id in listOf(match.teamAId, match.teamBId)) {
                if (id > 0 && id !in registered && registered.size < tournament.maxTeams &&
                    teamDAO().getTeamById(id) != null) {
                    tournamentTeamDAO().registerTeam(TournamentTeam(match.tournamentId, id))
                    registered.add(id)
                }
            }
        }
    }

    companion object {
        private var instance: AppDatabase? = null

        @Synchronized
        fun getDB(context: Context): AppDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "EsportManagerDB"
                )
                    .allowMainThreadQueries()
                    // Only needed for devices that ran the temporary version 5 build.
                    .addMigrations(object : Migration(5, 4) {
                        override fun migrate(db: SupportSQLiteDatabase) {
                            db.execSQL("DROP TABLE IF EXISTS local_changes")
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return instance!!
        }
    }
}
