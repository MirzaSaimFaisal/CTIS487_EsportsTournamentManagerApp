package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match (

    @PrimaryKey(autoGenerate = true)
    var matchId : Int = 0,

    var tournamentId: Int = 0, // which tournament the match belongs in
    var teamAId: Int = 0,
    var teamBId: Int = 0,
    var scoreA: Int = 0,
    var scoreB: Int = 0,
    var winnerTeamId: Int? = null, // before match starts, there is no winner (thats why its null)
    var round: String = "",
    var matchDate: String = "",
    var status: String = "Upcoming" // can be "Upcoming", "Live", or "Completed"
)