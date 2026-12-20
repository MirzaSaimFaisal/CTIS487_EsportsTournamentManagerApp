package com.example.ctis487_esportstournamentmanagerapp.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ctis487_esportstournamentmanagerapp.data.Player

@Dao
interface PlayerDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPlayer(player: Player)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPlayers(list: List<Player>)

    @Query("UPDATE players SET img = :url WHERE playerId = :id AND gamerTag = :tag AND img = ''")
    fun fillMissingPhoto(id: Int, tag: String, url: String)


    @Update
    fun updatePlayer(player: Player) : Int

    @Delete
    fun deletePlayer(player: Player) : Int

    @Query("SELECT COUNT(*) FROM players")
    fun getPlayerCount(): Int

    @Query("SELECT * FROM players ORDER BY playerName ASC")
    fun getAllPlayers() : LiveData<List<Player>>

    @Query("SELECT * FROM players WHERE playerId = :id")
    fun getPlayerById(id: Int) : Player?

    @Query("SELECT * FROM players WHERE teamId = :teamId")
    fun getPlayersByTeam(teamId: Int) : LiveData<List<Player>> // only displays players belonging to that specific team

    @Query("SELECT * FROM players WHERE teamId IN (:teamIds)")
    fun getPlayersByTeams(teamIds: List<Int>): List<Player>

    @Query("UPDATE players SET teamId = NULL WHERE teamId = :teamId")
    fun removePlayersFromTeam(teamId: Int): Int
}
