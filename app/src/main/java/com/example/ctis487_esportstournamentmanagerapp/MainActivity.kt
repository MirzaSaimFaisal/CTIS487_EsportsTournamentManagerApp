package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.TournamentAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.*
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMainBinding
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiClient
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiService
import com.example.ctis487_esportstournamentmanagerapp.utils.SoundManager
import com.example.ctis487_esportstournamentmanagerapp.workers.AllDataUpdateWorker
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var bindingMain: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var apiService: ApiService
    private lateinit var soundManager: SoundManager

    private lateinit var matchAdapter: MatchAdapter
    private lateinit var tournamentAdapter: TournamentAdapter

    private var currentMatches = arrayListOf<Match>()
    private var currentTeams = arrayListOf<Team>()
    private var currentTournaments = arrayListOf<Tournament>()
    private var currentTournamentTeams = arrayListOf<TournamentTeam>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(bindingMain.root)

        // database, API and sound
        db = AppDatabase.getDB(this)
        apiService = ApiClient.getClient().create(ApiService::class.java)
        soundManager = SoundManager(this)

        // RecyclerViews
        bindingMain.recyclerMatches.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        bindingMain.recyclerTournaments.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        setupAnimations()

        matchAdapter = MatchAdapter(this, arrayListOf())
        bindingMain.recyclerMatches.adapter = matchAdapter

        tournamentAdapter = TournamentAdapter(this, arrayListOf())
        bindingMain.recyclerTournaments.adapter = tournamentAdapter

        // observe Room (LiveData updates the screen after every sync)
        observeMatchData()
        observeTournamentData()

        // background synchronization
        scheduleAllDataSync()

        // navigation
        bindingMain.btnManageTeams.setOnClickListener {
            soundManager.playButtonClick()
            startActivity(Intent(this, TeamActivity::class.java))
        }

        bindingMain.tvViewAllMatches.setOnClickListener {
            soundManager.playButtonClick()
            startActivity(Intent(this, MatchActivity::class.java))
        }

        bindingMain.tvViewAllTournaments.setOnClickListener {
            soundManager.playButtonClick()
            startActivity(Intent(this, TournamentActivity::class.java))
        }

        // fetch data from API
        bindingMain.btnFetchAll.setOnClickListener {
            soundManager.playButtonClick()
            fetchAll()
        }
    }

    private fun setupAnimations() {
        bindingMain.recyclerMatches.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(this, R.anim.layout_fade_in)

        bindingMain.recyclerTournaments.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(this, R.anim.layout_fade_in)
    }

    // ---------- FETCH ----------

    private fun fetchAll() {
        setFetchLoading(true)

        apiService.getAll().enqueue(object : Callback<AllData> {

            override fun onResponse(call: Call<AllData>, response: Response<AllData>) {
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    try {
                        db.teamDAO().insertTeams(body.teams)
                        db.playerDAO().insertPlayers(body.players)
                        db.tournamentDAO().insertTournaments(body.tournaments)
                        db.matchDAO().insertMatches(body.matches)

                        // build tournament-team links from the matches
                        body.matches
                            .flatMap { match ->
                                listOf(match.teamAId, match.teamBId)
                                    .filter { it > 0 }
                                    .map { teamId -> TournamentTeam(match.tournamentId, teamId) }
                            }
                            .filter { it.tournamentId > 0 }
                            .distinct()
                            .forEach { db.tournamentTeamDAO().registerTeam(it) }

                        setFetchLoading(false)
                        Toast.makeText(
                            this@MainActivity,
                            "Data fetched successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        setFetchLoading(false)
                        showError("Database error: ${e.message}")
                    }
                } else {
                    setFetchLoading(false)
                    showError("Failed to fetch data: HTTP ${response.code()}")
                }
            }

            override fun onFailure(call: Call<AllData>, t: Throwable) {
                setFetchLoading(false)
                showError("Sync failed: ${t.message}")
            }
        })
    }

    private fun setFetchLoading(isLoading: Boolean) {
        bindingMain.btnFetchAll.isEnabled = !isLoading

        bindingMain.btnFetchAll.animate()
            .alpha(if (isLoading) 0.6f else 1f)
            .setDuration(200)
            .start()

        if (isLoading) {
            bindingMain.progressFetch.visibility = View.VISIBLE
            bindingMain.progressFetch.alpha = 0f
            bindingMain.progressFetch.animate()
                .alpha(1f)
                .setDuration(200)
                .start()
        } else {
            bindingMain.progressFetch.animate()
                .alpha(0f)
                .setDuration(200)
                .withEndAction { bindingMain.progressFetch.visibility = View.GONE }
                .start()
        }
    }

    private fun scheduleAllDataSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<AllDataUpdateWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "all_data_sync",
            ExistingPeriodicWorkPolicy.KEEP,   // no duplicates on every launch
            request
        )
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    // ---------- OBSERVERS ----------

    private fun observeMatchData() {
        db.matchDAO().getAllMatches().observe(this) { matches ->
            // new list each time, so it never shares state with the adapter's copy
            currentMatches = ArrayList()

            val featuredMatch =
                matches.firstOrNull { it.status == "Live" }
                    ?: matches.firstOrNull { it.status == "Upcoming" }
                    ?: matches.firstOrNull()

            if (featuredMatch != null) {
                currentMatches.add(featuredMatch)
            }

            matchAdapter.updateData(currentMatches, currentTeams)
            bindingMain.recyclerMatches.scheduleLayoutAnimation()
        }

        db.teamDAO().getAllTeams().observe(this) { teams ->
            currentTeams = ArrayList(teams)

            matchAdapter.updateData(currentMatches, currentTeams)
            bindingMain.recyclerMatches.scheduleLayoutAnimation()
        }
    }

    private fun observeTournamentData() {
        db.tournamentDAO().getAllTournaments().observe(this) { tournaments ->
            currentTournaments = ArrayList()

            // prefer an ongoing tournament, otherwise the first one
            val featured = tournaments.firstOrNull { it.status == "Ongoing" }
                ?: tournaments.firstOrNull()

            if (featured != null) {
                currentTournaments.add(featured)
            }

            tournamentAdapter.updateData(currentTournaments, currentTournamentTeams)
            bindingMain.recyclerTournaments.scheduleLayoutAnimation()
        }

        db.tournamentTeamDAO().getAllTournamentTeams().observe(this) { tournamentTeams ->
            currentTournamentTeams = ArrayList(tournamentTeams)

            tournamentAdapter.updateData(currentTournaments, currentTournamentTeams)
            bindingMain.recyclerTournaments.scheduleLayoutAnimation()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }
}