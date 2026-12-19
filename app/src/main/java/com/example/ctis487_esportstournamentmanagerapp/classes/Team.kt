package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class Team (

    @PrimaryKey(autoGenerate = true)
    val teamId: Int = 0,

    val teamName: String = "",
    val game : String = "",
    val region : String? = null, // Not every team necessarily has a region specified hence can be null
    val wins: Int = 0,
    val losses: Int = 0,
    val img: String = ""
)