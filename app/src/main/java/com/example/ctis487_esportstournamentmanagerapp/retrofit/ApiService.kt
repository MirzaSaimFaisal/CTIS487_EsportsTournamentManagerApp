package com.example.ctis487_esportstournamentmanagerapp.retrofit

import com.example.ctis487_esportstournamentmanagerapp.data.AllData
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("b/6LDFT")
    fun getAll(): Call<AllData>
}