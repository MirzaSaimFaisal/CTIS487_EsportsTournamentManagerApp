package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class Player (

    @PrimaryKey(autoGenerate = true)
    val playerId: Int = 0,

    val playerName: String = "",
    //@SerializedName("gamer_tag")
    val gamerTag: String = "",
    val role: String = "",
    val teamId: Int? = null,
    val matchesPlayed: Int = 0,
    val wins: Int = 0,
    val img: String = "",
    var rating: Double = 0.0
)