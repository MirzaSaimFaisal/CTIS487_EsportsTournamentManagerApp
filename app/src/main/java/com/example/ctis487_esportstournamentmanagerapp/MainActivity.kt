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
import com.example.ctis487_esportstournamentmanagerapp.workers.AllDataUpdateWorker
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    lateinit var bindingMain : ActivityMainBinding
    lateinit var db: AppDatabase

    lateinit var matchAdapter: MatchAdapter
    lateinit var tournamentAdapter: TournamentAdapter
    lateinit var apiService: ApiService

    private var currentMatches = arrayListOf<Match>()
    private var currentTeams = arrayListOf<Team>()

    private var currentTournaments = arrayListOf<Tournament>()
    private var currentTournamentTeams = arrayListOf<TournamentTeam>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(bindingMain.root)

        // initialize database and API
        db = AppDatabase.getDB(this)
        apiService = ApiClient.getClient().create(ApiService::class.java)
        //db.clearAllTables()

        // setup RecyclerViews
        bindingMain.recyclerMatches.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        bindingMain.recyclerTournaments.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        // setup card animations
        setupAnimations()

        // observe database information
        matchAdapter = MatchAdapter(this, arrayListOf())
        bindingMain.recyclerMatches.adapter = matchAdapter

        observeMatchData()

        tournamentAdapter = TournamentAdapter(this, arrayListOf())
        bindingMain.recyclerTournaments.adapter = tournamentAdapter

        observeTournamentData()

        // schedule background synchronization
        scheduleAllDataSync()

        // navigation -> Teams
        bindingMain.btnManageTeams.setOnClickListener {

            val intent = Intent(this, TeamActivity::class.java)

            startActivity(intent)
        }

        // navigation -> All matches
        bindingMain.tvViewAllMatches.setOnClickListener {
            val intent = Intent(this, MatchActivity::class.java)
            startActivity(intent)
        }

        // fetch data from API
        bindingMain.btnFetchAll.setOnClickListener {
            fetchAll()
        }
    }

    private fun setupAnimations() {
        bindingMain.recyclerMatches.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(
                this,
                R.anim.layout_fade_in
            )

        bindingMain.recyclerTournaments.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(
                this,
                R.anim.layout_fade_in
            )
    }

    // fetch data from retrofit
    private fun fetchAll() {
        setFetchLoading(true)
        //bindingMain.btnFetchAll.isEnabled = false

        apiService.getAll().enqueue(object : Callback<AllData> {

            override fun onResponse(call: Call<AllData>, response: Response<AllData>) {
                //bindingMain.btnFetchAll.isEnabled = true
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    try {
                        db.teamDAO().insertTeams(body.teams)
                        db.playerDAO().insertPlayers(body.players)
                        db.tournamentDAO().insertTournaments(body.tournaments)
                        db.matchDAO().insertMatches(body.matches)

                        /*body.matches
                            .flatMap {
                                listOf(
                                    TournamentTeam(it.tournamentId, it.teamAId),
                                    TournamentTeam(it.tournamentId, it.teamBId)
                                )
                            }
                            .distinct()
                            .forEach { db.tournamentTeamDAO().registerTeam(it)
                        }*/
                        body.matches
                            .flatMap { match ->
                                listOf(match.teamAId, match.teamBId)
                                    .filter { it > 0 }
                                    .map { teamId ->
                                        TournamentTeam(match.tournamentId, teamId)
                                    }
                            }
                            .filter { it.tournamentId > 0 }
                            .distinct()
                            .forEach {
                                db.tournamentTeamDAO().registerTeam(it)
                            }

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
                    // update your adapters here, e.g. tournamentAdapter.submitList(body.tournaments)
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

    // fetch loading animation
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
                .withEndAction {

                    bindingMain.progressFetch.visibility = View.GONE
                }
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
            ExistingPeriodicWorkPolicy.KEEP,   // don't create duplicates on every app launch
            request
        )
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun observeMatchData() {
        db.matchDAO().getAllMatches().observe(this) { matches ->
            //currentMatches = ArrayList()
            currentMatches.clear()
            /*if (matches.isNotEmpty()) {
                currentMatches.add(matches[0])
            }*/
            val featuredMatch =
                matches.firstOrNull { it.status == "Live" }
                    ?: matches.firstOrNull { it.status == "Upcoming" }
                    ?: matches.firstOrNull()

            if (featuredMatch != null) {
                currentMatches.add(featuredMatch)
            }

            matchAdapter.updateData(
                currentMatches,
                currentTeams
            )
            // start card animation after data arrives
            bindingMain.recyclerMatches.scheduleLayoutAnimation()
        }

        db.teamDAO().getAllTeams().observe(this) { teams ->
            currentTeams = ArrayList(teams)

            matchAdapter.updateData(
                currentMatches,
                currentTeams
            )

            bindingMain.recyclerMatches.scheduleLayoutAnimation()
        }
    }

    private fun observeTournamentData() {
        db.tournamentDAO().getAllTournaments().observe(this) { tournaments ->
            currentTournaments = ArrayList(tournaments)

            tournamentAdapter.updateData(
                currentTournaments,
                currentTournamentTeams
            )
            bindingMain.recyclerTournaments.scheduleLayoutAnimation()
        }

        db.tournamentTeamDAO().getAllTournamentTeams().observe(this) { tournamentTeams ->
            currentTournamentTeams = ArrayList(tournamentTeams)

            tournamentAdapter.updateData(
                currentTournaments,
                currentTournamentTeams
            )
            bindingMain.recyclerTournaments.scheduleLayoutAnimation()
        }
    }
}