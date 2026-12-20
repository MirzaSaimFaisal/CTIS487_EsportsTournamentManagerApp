package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.classes.Match
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMatchBinding
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiClient
import com.example.ctis487_esportstournamentmanagerapp.retrofit.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchBinding
    private lateinit var apiService: ApiService
    private lateinit var matchAdapter: MatchAdapter
    private lateinit var db: AppDatabase

    private var teams = ArrayList<Team>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDB(this)
        apiService = ApiClient.getClient().create(ApiService::class.java)

        binding.toolbar.setNavigationOnClickListener { finish() }

        matchAdapter = MatchAdapter(this, ArrayList())
        binding.recyclerMatches.layoutManager = LinearLayoutManager(this)
        binding.recyclerMatches.adapter = matchAdapter

        binding.btnFetchMatches.setOnClickListener {
            binding.btnFetchMatches.isEnabled = false
            fetchTeams()
        }
    }

    // ---------- FETCH: teams -> matches ----------

    private fun fetchTeams() {
        apiService.getTeams().enqueue(object : Callback<List<Team>> {
            override fun onResponse(call: Call<List<Team>>, response: Response<List<Team>>) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    db.teamDAO().insertTeams(body)
                    teams = ArrayList(body)
                    fetchMatches()
                } else {
                    showError("Failed to fetch teams")
                }
            }

            override fun onFailure(call: Call<List<Team>>, t: Throwable) {
                showError("Teams: ${t.message}")
            }
        })
    }

    private fun fetchMatches() {
        apiService.getMatches().enqueue(object : Callback<List<Match>> {
            override fun onResponse(call: Call<List<Match>>, response: Response<List<Match>>) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    db.matchDAO().insertMatches(body)

                    binding.btnFetchMatches.isEnabled = true
                    binding.tvEmptyHint.visibility = View.GONE
                    matchAdapter.updateData(body, teams)

                    Toast.makeText(
                        this@MatchActivity,
                        "Fetched ${body.size} matches",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showError("Failed to fetch matches")
                }
            }

            override fun onFailure(call: Call<List<Match>>, t: Throwable) {
                showError("Matches: ${t.message}")
            }
        })
    }

    private fun showError(message: String) {
        binding.btnFetchMatches.isEnabled = true
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // ---------- DETAIL CARD (called from MatchAdapter) ----------

    private fun teamName(id: Int): String {
        for (team in teams) {
            if (team.teamId == id) {
                return team.teamName
            }
        }
        return if (id == 0) "TBD" else "Former team"
    }

    fun showMatchDetail(match: Match) {
        binding.matchHeader.visibility = View.VISIBLE

        binding.tvMatchEvent.text = match.round + " • " + match.matchDate
        binding.tvMatchStatus.text = match.status

        if (match.status == "Upcoming") {
            binding.tvMatchScore.text = "vs"
        } else {
            binding.tvMatchScore.text = "${match.scoreA} : ${match.scoreB}"
        }

        binding.tvTeamAName.text = teamName(match.teamAId)
        binding.tvTeamBName.text = teamName(match.teamBId)
    }
}