package com.example.ctis487_esportstournamentmanagerapp.retrofit

import com.example.ctis487_esportstournamentmanagerapp.classes.Match
import com.example.ctis487_esportstournamentmanagerapp.classes.Player
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.classes.Tournament
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("b/NTVL1")
    fun getTeams(): Call<List<Team>>

    @GET("b/QU02V")
    fun getPlayers(): Call<List<Player>>

    @GET("b/MOQKS")
    fun getTournaments(): Call<List<Tournament>>

    @GET("b/0YGVY")
    fun getMatches(): Call<List<Match>>
}