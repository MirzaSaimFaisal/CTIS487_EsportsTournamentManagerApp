package com.example.ctis487_esportstournamentmanagerapp.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiClient
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiService

class AllDataUpdateWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            val body = ApiClient.getClient().create(ApiService::class.java)
                .getAll().execute().body() ?: return Result.retry()

            val db = AppDatabase.getDB(applicationContext)   // <- context comes from here
            db.teamDAO().insertTeams(body.teams)
            db.playerDAO().insertPlayers(body.players)
            db.tournamentDAO().insertTournaments(body.tournaments)
            db.matchDAO().insertMatches(body.matches)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}