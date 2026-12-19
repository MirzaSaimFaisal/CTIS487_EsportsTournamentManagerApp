package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ctis487_esportstournamentmanagerapp.classes.Tournament

@Dao
interface TournamentDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTournament(tournament: Tournament)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTournaments(tournament: List<Tournament>)

    @Update
    fun updateTournament(tournament: Tournament) : Int

    @Delete
    fun deleteTournament(tournament: Tournament) : Int

    @Query("SELECT * FROM tournaments ORDER BY startDate ASC")
    fun getAllTournaments() : LiveData<List<Tournament>>

    @Query("SELECT * FROM tournaments WHERE tournamentId = :id")
    fun getTournamentById(id: Int) : Tournament?

    @Query("SELECT * FROM tournaments WHERE status = :status")
    fun getTournamentsByStatus(status: String) : LiveData<List<Tournament>> // filters tournaments according to status
}