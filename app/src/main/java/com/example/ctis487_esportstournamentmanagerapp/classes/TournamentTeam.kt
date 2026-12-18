package com.example.ctis487_esportstournamentmanagerapp.classes

import androidx.room.Entity

@Entity(
    tableName = "tournament_teams",
    primaryKeys = ["tournamentId", "teamId"] // composite primary key (combination of tournament id and team id must be unique)
)
data class TournamentTeam (

    val tournamentId: Int,
    val teamId: Int
)