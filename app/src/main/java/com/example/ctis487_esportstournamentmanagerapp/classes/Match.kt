package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "matches")
data class Match (

    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    var matchId : Int = 0,

    var tournamentId: Int = 0, // which tournament the match belongs in
    var teamAId: Int = 0,
    var teamBId: Int = 0,
    var scoreA: Int = 0,
    var scoreB: Int = 0,
    @SerializedName("winnerId")
    var winnerTeamId: Int? = null, // before match starts, there is no winner (thats why its null)
    var round: String = "",
    @SerializedName("scheduledAt")
    var matchDate: String = "",
    var status: String = "Upcoming" // can be "Upcoming", "Live", or "Completed"
)