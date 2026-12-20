package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ctis487_esportstournamentmanagerapp.data.Match

@Dao
interface MatchDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMatch(match: Match)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertMatches(matches: List<Match>)

    @Update
    fun updateMatch(match: Match) : Int

    @Delete
    fun deleteMatch(match: Match) : Int

    @Query("SELECT * FROM matches ORDER BY matchDate ASC")
    fun getAllMatches() : LiveData<List<Match>>

    @Query("SELECT * FROM matches WHERE matchId = :id")
    fun getMatchById(id: Int) : Match?

    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY matchDate ASC")
    fun getMatchesByTournament(tournamentId: Int) : LiveData<List<Match>> // only gets the matches from that tournament

    @Query("SELECT * FROM matches WHERE status = :status")
    fun getMatchesByStatus(status: String) : LiveData<List<Match>> // only gets matches from that status -> "Upcoming", "Live", or "Completed"

    @Query("DELETE FROM matches WHERE tournamentId = :tournamentId")
    fun deleteMatchesByTournament(tournamentId: Int): Int
}