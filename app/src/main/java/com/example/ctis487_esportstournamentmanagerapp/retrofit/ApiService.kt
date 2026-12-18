package com.example.ctis487_esportstournamentmanagerapp.retrofit

import com.example.ctis487_esportstournamentmanagerapp.classes.Match
import com.example.ctis487_esportstournamentmanagerapp.classes.Player
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.classes.Tournament
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("b/XVWWW")
    fun getTeams(): Call<List<Team>>

    @GET("b/YKROT")
    fun getPlayers(): Call<List<Player>>

    @GET("b/F6U7J")
    fun getTournaments(): Call<List<Tournament>>

    @GET("b/VM0X2")
    fun getMatches(): Call<List<Match>>
}