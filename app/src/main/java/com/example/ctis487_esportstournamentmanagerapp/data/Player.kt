package com.example.ctis487_esportstournamentmanagerapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "players")
data class Player (

    @PrimaryKey(autoGenerate = true)
    @SerializedName(value = "playerId", alternate = ["id"])
    val playerId: Int = 0,

    @SerializedName(value = "playerName", alternate = ["name"])
    val playerName: String = "",

    @SerializedName(value = "gamerTag", alternate = ["gamer_tag"])
    val gamerTag: String = "",
    val role: String = "",
    val teamId: Int? = null,
    val matchesPlayed: Int = 0,
    val wins: Int = 0,
    @SerializedName("img")
    val img: String = "",
    var rating: Double = 0.0
)