package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TournamentTeam {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun registerTeam(tournamentTeam: TournamentTeam) : Long

    @Delete
    fun removeTeam(tournamentTeam: TournamentTeam)

    @Query("SELECT * FROM tournament_teams WHERE tournamentId = :tournamentId")
    fun getTeamsByTournament(tournamentId: Int) : LiveData<List<TournamentTeam>>
}