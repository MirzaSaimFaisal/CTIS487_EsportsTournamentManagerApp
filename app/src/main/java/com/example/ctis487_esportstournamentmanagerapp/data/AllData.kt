package com.example.ctis487_esportstournamentmanagerapp.data

import com.google.gson.annotations.SerializedName

data class AllData(
    @SerializedName("teams")
    val teams: List<Team>,
    @SerializedName("players")
    val players: List<Player>,
    @SerializedName("tournaments")
    val tournaments: List<Tournament>,
    @SerializedName("matches")
    val matches: List<Match>
)