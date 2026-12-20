package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.bumptech.glide.Glide
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogSetResultBinding
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam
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
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogAddMatchBinding

class MatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchBinding
    private lateinit var matchAdapter: MatchAdapter
    private lateinit var playersAdapterA: MatchPlayerAdapter
    private lateinit var playersAdapterB: MatchPlayerAdapter
    private lateinit var db: AppDatabase


    private var matches = ArrayList<Match>()
    private var teams = ArrayList<Team>()
    private var tournaments = ArrayList<Tournament>()

    private var selectedId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDB(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        selectedId = savedInstanceState?.getInt("matchId") ?: intent.getIntExtra("matchId", 0)
        matchAdapter = MatchAdapter(this, ArrayList(), onSwipeDelete = { match, itemView ->
            showDeleteConfirmation(match, itemView)
        }) { match ->
            selectedId = match.matchId
            refreshDetail()
            binding.matchScroll.scrollTo(0, 0)
        }
        binding.recyclerMatches.layoutManager = LinearLayoutManager(this)
        binding.recyclerMatches.adapter = matchAdapter

        playersAdapterA = MatchPlayerAdapter()
        playersAdapterB = MatchPlayerAdapter()
        binding.recyclerPlayersA.layoutManager = LinearLayoutManager(this)
        binding.recyclerPlayersB.layoutManager = LinearLayoutManager(this)
        binding.recyclerPlayersA.adapter = playersAdapterA
        binding.recyclerPlayersB.adapter = playersAdapterB

        binding.btnAddMatch.setOnClickListener { showAddMatchDialog() }

        observeData()
    }

    private fun showDeleteConfirmation(match: Match, itemView: View) {

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Match?")
            .setMessage("Are you sure you want to delete this match?")
            .setPositiveButton("Delete") { _, _ ->
                db.deleteMatch(this, match)
                Toast.makeText(this, "Match deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel") { _, _ ->
                restoreMatchCard(itemView)
            }
            .setOnCancelListener {
                restoreMatchCard(itemView)
            }
            .show()
    }

    private fun restoreMatchCard(itemView: View) {
        itemView.animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(200)
            .start()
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
                target.setText(String.format(java.util.Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day))
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showAddMatchDialog() {
        val teams = this.teams.toList()
        val tournaments = this.tournaments.toList()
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

            val registered = db.tournamentTeamDAO().registeredIds(tournament.tournamentId)
            val teamIds = listOf(teamA.teamId, teamB.teamId)
            val newTeams = teamIds.count { it !in registered }

            if (tournament.status == "Completed") {
                Toast.makeText(this, "Tournament is completed", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!teamA.game.equals(tournament.game, true) || !teamB.game.equals(tournament.game, true)) {
                Toast.makeText(this, "Select teams playing the tournament game", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (date < tournament.startDate.take(10) || date > tournament.endDate.take(10)) {
                Toast.makeText(this, "Pick a date within the tournament", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (registered.size + newTeams > tournament.maxTeams) {
                Toast.makeText(this, "Not enough tournament slots", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val match = Match(
                tournamentId = tournament.tournamentId,
                teamAId = teamA.teamId,
                teamBId = teamB.teamId,
                round = round,
                matchDate = date
            )
            db.matchDAO().insertMatch(match)
            for (id in teamIds) {
                db.tournamentTeamDAO().registerTeam(TournamentTeam(tournament.tournamentId, id))
            }
            Toast.makeText(this, "Match added", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun observeData() {
        db.matchDAO().getAllMatches().observe(this) { list ->
            matches = ArrayList(list)
            matchAdapter.updateData(matches, teams)
            refreshDetail()
        }

        db.teamDAO().getAllTeams().observe(this) { list ->
            teams = ArrayList(list)
            matchAdapter.updateData(matches, teams)
            refreshDetail()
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

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("matchId", selectedId)
        super.onSaveInstanceState(outState)
    }

    private fun refreshDetail() {
        val match = matches.find { it.matchId == selectedId }
        if (match == null) {
            binding.matchHeader.visibility = View.GONE
            return
        }
        binding.matchHeader.visibility = View.VISIBLE
        binding.btnSetResult.visibility = if (match.status == "Upcoming") View.VISIBLE else View.GONE
        binding.btnSetResult.setOnClickListener { showResultDialog(match) }

        binding.tvMatchEvent.text = match.round + " • " + match.matchDate
        binding.tvMatchStatus.text = match.status

        binding.tvMatchScore.text =
            if (match.status == "Upcoming") "vs" else "${match.scoreA} : ${match.scoreB}"

        binding.tvTeamAName.text = teamName(match.teamAId)
        binding.tvTeamBName.text = teamName(match.teamBId)
        Glide.with(this)
            .load(teams.find { it.teamId == match.teamAId }?.img)
            .error(android.R.drawable.ic_menu_gallery)
            .into(binding.imgTeamA)
        Glide.with(this)
            .load(teams.find { it.teamId == match.teamBId }?.img)
            .error(android.R.drawable.ic_menu_gallery)
            .into(binding.imgTeamB)

        val players = db.playerDAO().getPlayersByTeams(listOf(match.teamAId, match.teamBId))
        playersAdapterA.updateData(players.filter { it.teamId == match.teamAId }.take(5))
        playersAdapterB.updateData(players.filter { it.teamId == match.teamBId }.take(5))
    }

    private fun showResultDialog(match: Match) {
        val d = DialogSetResultBinding.inflate(layoutInflater)
        d.tvTeamALabel.text = teamName(match.teamAId)
        d.tvTeamBLabel.text = teamName(match.teamBId)

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnSave.setOnClickListener {
            val scoreA = d.etScoreA.text.toString().toIntOrNull()
            val scoreB = d.etScoreB.text.toString().toIntOrNull()
            if (scoreA == null || scoreA < 0) {
                d.etScoreA.error = "Enter a valid score"
                return@setOnClickListener
            }
            if (scoreB == null || scoreB < 0) {
                d.etScoreB.error = "Enter a valid score"
                return@setOnClickListener
            }

            val winner = when {
                scoreA > scoreB -> match.teamAId
                scoreB > scoreA -> match.teamBId
                else -> null
            }
            db.matchDAO().updateMatch(match.copy(
                scoreA = scoreA,
                scoreB = scoreB,
                winnerTeamId = winner,
                status = "Completed"
            ))
            dialog.dismiss()
        }
        dialog.show()
    }
}
