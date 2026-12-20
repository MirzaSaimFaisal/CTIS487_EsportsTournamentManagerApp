package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam

@Dao
interface TournamentTeamDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE) // ignores insertion if combination of IDs already exists
    fun registerTeam(tournamentTeam: TournamentTeam) : Long // if duplicate, then returns -1 else rowID (thats why it returns Long)

    @Query("SELECT teamId FROM tournament_teams WHERE tournamentId = :id")
    fun registeredIds(id: Int): List<Int>

    @Delete
    fun removeTeam(tournamentTeam: TournamentTeam)

    @Query("SELECT * FROM tournament_teams")
    fun getAllTournamentTeams() : LiveData<List<TournamentTeam>>

    @Query("SELECT * FROM tournament_teams WHERE tournamentId = :tournamentId")
    fun getTeamsByTournament(tournamentId: Int) : LiveData<List<TournamentTeam>> // retrieves all teams registrations for a particular tournament

    @Query("SELECT * FROM tournament_teams WHERE teamId = :teamId")
    fun getTournamentByTeam(teamId: Int) : LiveData<List<TournamentTeam>> // retrieves all tournament registrations for a particular team

    @Query("DELETE FROM tournament_teams WHERE teamId = :teamId")
    fun unregisterTeamFromAllTournaments(teamId: Int): Int

    @Query("DELETE FROM tournament_teams WHERE tournamentId = :tournamentId")
    fun unregisterAllTeamsFromTournament(tournamentId: Int): Int
}