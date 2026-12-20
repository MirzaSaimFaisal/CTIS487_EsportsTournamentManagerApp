package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "teams")
data class Team (

    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    val teamId: Int = 0,

    @SerializedName("name")
    val teamName: String = "",
    val game : String = "",

    @SerializedName("country")
    val region : String? = null, // Not every team necessarily has a region specified hence can be null
    val wins: Int = 0,
    val losses: Int = 0,

    @SerializedName("imageUrl")
    val img: String = ""
)