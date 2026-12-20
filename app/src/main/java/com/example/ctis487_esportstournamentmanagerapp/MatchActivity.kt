package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchPlayerAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.PlayerAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.Match
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMatchBinding

class MatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchBinding
    private lateinit var matchAdapter: MatchAdapter
    private lateinit var playersAdapterA: MatchPlayerAdapter
    private lateinit var playersAdapterB: MatchPlayerAdapter
    private lateinit var db: AppDatabase


    private var matches = ArrayList<Match>()
    private var teams = ArrayList<Team>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDB(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        matchAdapter = MatchAdapter(this, ArrayList())
        binding.recyclerMatches.layoutManager = LinearLayoutManager(this)
        binding.recyclerMatches.adapter = matchAdapter

        playersAdapterA = MatchPlayerAdapter()
        playersAdapterB = MatchPlayerAdapter()
        binding.recyclerPlayersA.layoutManager = LinearLayoutManager(this)
        binding.recyclerPlayersB.layoutManager = LinearLayoutManager(this)
        binding.recyclerPlayersA.adapter = playersAdapterA
        binding.recyclerPlayersB.adapter = playersAdapterB

        observeData()
    }

    private fun observeData() {
        db.matchDAO().getAllMatches().observe(this) { list ->
            matches = ArrayList(list)
            matchAdapter.updateData(matches, teams)
        }

        db.teamDAO().getAllTeams().observe(this) { list ->
            teams = ArrayList(list)
            matchAdapter.updateData(matches, teams)
        }
    }

    private fun teamName(id: Int): String {
        for (team in teams) {
            if (team.teamId == id) return team.teamName
        }
        return if (id == 0) "TBD" else "Former team"
    }

    fun showMatchDetail(match: Match) {
        binding.matchHeader.visibility = View.VISIBLE

        binding.tvMatchEvent.text = match.round + " • " + match.matchDate
        binding.tvMatchStatus.text = match.status

        binding.tvMatchScore.text =
            if (match.status == "Upcoming") "vs" else "${match.scoreA} : ${match.scoreB}"

        binding.tvTeamAName.text = teamName(match.teamAId)
        binding.tvTeamBName.text = teamName(match.teamBId)

        val players = db.playerDAO()
            .getPlayersByTeams(listOf(match.teamAId, match.teamBId))
        playersAdapterA.updateData(
            players.filter { it.teamId == match.teamAId }.take(5)
        )

        playersAdapterB.updateData(
            players.filter { it.teamId == match.teamBId }.take(5)
        )
    }
}