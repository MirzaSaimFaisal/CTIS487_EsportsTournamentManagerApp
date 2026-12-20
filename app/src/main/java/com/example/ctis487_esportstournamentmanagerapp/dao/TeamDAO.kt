package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ctis487_esportstournamentmanagerapp.data.*

@Dao
interface TeamDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTeam(team: Team)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertTeams(teams: List<Team>)

    @Query("UPDATE teams SET img = :url WHERE teamId = :id AND teamName = :name AND img = ''")
    fun fillMissingLogo(id: Int, name: String, url: String)

    @Update
    fun update(team: Team) : Int

    @Delete
    fun deleteTeam(team: Team) : Int

    @Query("SELECT * FROM teams ORDER BY teamName ASC")
    fun getAllTeams() : LiveData<List<Team>> // when new team added, getAllTeams() can automatically receive the updated list

    @Query("SELECT * FROM teams WHERE teamId = :id") // retrieves the team whose ID matches the parameter id
    fun getTeamById(id: Int) : Team?

    @Query("SELECT * FROM teams WHERE teamId = :id")
    fun observeTeam(id: Int): LiveData<Team?>

    @Query("SELECT COUNT(*) FROM teams")
    fun getTeamCount(): Int
}
