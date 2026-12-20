package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "tournaments")
data class Tournament (

    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    var tournamentId : Int = 0,

    @SerializedName("name")
    var tournamentName : String = "",
    var game : String = "",
    var format: String = "", // Single Elimination, Double Elimination, or Round Robin
    var startDate: String = "",
    var endDate: String = "",
    var maxTeams: Int = 16,
    var status: String = "Upcoming" // can use 3 statuses "Upcoming", "Ongoing", "Completed"
)