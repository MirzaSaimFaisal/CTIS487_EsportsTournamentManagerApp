package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class Tournament (

    @PrimaryKey(autoGenerate = true)
    var tournamentId : Int = 0,

    var tournamentName : String = "",
    var game : String = "",
    var format: String = "", // Single Elimination, Double Elimination, or Round Robin
    var startDate: String = "",
    var endDate: String = "",
    var maxTeams: Int = 16,
    var status: String = "Upcoming" // can use 3 statuses "Upcoming", "Ongoing", "Completed"
)