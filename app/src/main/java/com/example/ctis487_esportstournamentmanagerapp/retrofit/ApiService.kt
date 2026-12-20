package com.example.ctis487_esportstournamentmanagerapp.retrofit

import com.example.ctis487_esportstournamentmanagerapp.data.AllData
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
//    @GET("b/G0IX4")
    @GET("b/LFVN9")
    fun getAll(): Call<AllData>
}