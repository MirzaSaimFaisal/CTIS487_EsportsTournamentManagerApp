package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchPlayerAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.Match
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.data.Tournament
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMatchBinding
import android.app.DatePickerDialog
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import java.util.Calendar
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogAddMatchBinding
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogSetResultBinding

class MatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchBinding
    private lateinit var matchAdapter: MatchAdapter
    private lateinit var playersAdapterA: MatchPlayerAdapter
    private lateinit var playersAdapterB: MatchPlayerAdapter
    private lateinit var db: AppDatabase


    private var matches = ArrayList<Match>()
    private var teams = ArrayList<Team>()
    private var tournaments = ArrayList<Tournament>()

    private var selectedMatch: Match? = null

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

        binding.btnAddMatch.setOnClickListener { showAddMatchDialog() }

        binding.btnSetResult.setOnClickListener {
            selectedMatch?.let { showResultDialog(it) }
        }

        observeData()
    }

    private fun darkAdapter(items: List<String>): ArrayAdapter<String> {
        val textColor = ContextCompat.getColor(this, R.color.primary_text)
        val bgColor = ContextCompat.getColor(this, R.color.item_background)

        return object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, items
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(textColor)
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getDropDownView(position, convertView, parent) as TextView
                v.setTextColor(textColor)
                v.setBackgroundColor(bgColor)
                return v
            }
        }
    }

    private fun pickDate(target: EditText) {
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                target.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showAddMatchDialog() {
        if (tournaments.isEmpty() || teams.size < 2) {
            Toast.makeText(this, "Sync data or create a tournament and teams first", Toast.LENGTH_LONG).show()
            return
        }

        val d = DialogAddMatchBinding.inflate(layoutInflater)

        d.spinnerTournament.adapter = darkAdapter(tournaments.map { it.tournamentName })
        d.spinnerTeamA.adapter = darkAdapter(teams.map { it.teamName })
        d.spinnerTeamB.adapter = darkAdapter(teams.map { it.teamName })
        d.spinnerTeamB.setSelection(1)   // different default from Team A

        d.etMatchDate.setOnClickListener { pickDate(d.etMatchDate) }

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        d.btnCancel.setOnClickListener { dialog.dismiss() }

        d.btnSave.setOnClickListener {
            val tournament = tournaments[d.spinnerTournament.selectedItemPosition]
            val teamA = teams[d.spinnerTeamA.selectedItemPosition]
            val teamB = teams[d.spinnerTeamB.selectedItemPosition]
            val round = d.etRound.text.toString().trim()
            val date = d.etMatchDate.text.toString()

            when {
                teamA.teamId == teamB.teamId -> {
                    Toast.makeText(this, "Pick two different teams", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                round.isEmpty() -> { d.etRound.error = "Enter a round"; return@setOnClickListener }
                date.isEmpty() -> {
                    Toast.makeText(this, "Pick a match date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            db.matchDAO().insertMatch(
                Match(
                    tournamentId = tournament.tournamentId,
                    teamAId = teamA.teamId,
                    teamBId = teamB.teamId,
                    round = round,
                    matchDate = date,
                    status = "Upcoming"
                )
            )

            // register both teams in the tournament so its team count stays correct
            db.tournamentTeamDAO().registerTeam(TournamentTeam(tournament.tournamentId, teamA.teamId))
            db.tournamentTeamDAO().registerTeam(TournamentTeam(tournament.tournamentId, teamB.teamId))

            Toast.makeText(this, "Match added", Toast.LENGTH_SHORT).show()
            dialog.dismiss()   // the list updates itself through LiveData
        }

        dialog.show()
    }

    private fun observeData() {
        db.matchDAO().getAllMatches().observe(this) { list ->
            matches = ArrayList(list)
            matchAdapter.updateData(matches, teams)

            // keep showing the same match, using fresh data
            selectedMatch?.let { current ->
                matches.firstOrNull { it.matchId == current.matchId }?.let { showMatchDetail(it) }
            }
        }

        db.teamDAO().getAllTeams().observe(this) { list ->
            teams = ArrayList(list)
            matchAdapter.updateData(matches, teams)
        }

        db.tournamentDAO().getAllTournaments().observe(this) { list ->
            tournaments = ArrayList(list)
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

        selectedMatch = match
        binding.btnSetResult.visibility =
            if (match.status == "Completed") View.GONE else View.VISIBLE
    }

    private fun showResultDialog(match: Match) {
        val d = DialogSetResultBinding.inflate(layoutInflater)
        d.tvTeamALabel.text = teamName(match.teamAId)
        d.tvTeamBLabel.text = teamName(match.teamBId)

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        d.btnCancel.setOnClickListener { dialog.dismiss() }

        d.btnSave.setOnClickListener {
            val a = d.etScoreA.text.toString().toIntOrNull()
            val b = d.etScoreB.text.toString().toIntOrNull()

            when {
                a == null || b == null -> {
                    Toast.makeText(this, "Enter both scores", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                a == b -> {
                    Toast.makeText(this, "A match can't end in a tie", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val updated = match.copy(
                scoreA = a!!,
                scoreB = b!!,
                winnerTeamId = if (a > b) match.teamAId else match.teamBId,
                status = "Completed"
            )

            db.matchDAO().updateMatch(updated)
            showMatchDetail(updated)   // refresh the card; the list updates through LiveData
            dialog.dismiss()
        }

        dialog.show()
    }
}