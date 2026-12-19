package com.example.ctis487_esportstournamentmanagerapp.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ctis487_esportstournamentmanagerapp.dao.TournamentDAO
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiService

class TournamentUpdateWorker(
    context: Context,
    params: WorkerParameters,
    private val tournamentDao: TournamentDAO,
    private val apiService: ApiService
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Fetch tournaments from remote API
            val response = apiService.getTournaments().execute()

            if (response.isSuccessful) {
                val tournaments = response.body() ?: emptyList()

                // Update local database
                tournamentDao.insertTournaments(tournaments)

                Result.success()
            } else {
                Result.retry()
            }

        } catch (e: Exception) {
            Result.retry()
        }
    }
}