package com.example.ctis487_esportstournamentmanagerapp

import android.R.color
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.TournamentAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.Tournament
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityTournamentBinding
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogAddTournamentBinding
import java.util.Calendar
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.Match
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogAddTeamsBinding
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogTournamentDetailBinding

class TournamentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTournamentBinding
    private lateinit var db: AppDatabase
    private lateinit var tournamentAdapter: TournamentAdapter

    private var tournaments = ArrayList<Tournament>()
    private var tournamentTeams = ArrayList<TournamentTeam>()
    private var teams = ArrayList<Team>()
    private var matches = ArrayList<Match>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTournamentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDB(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        tournamentAdapter = TournamentAdapter(
            this,
            arrayListOf(),
            onTournamentClick = { showTournamentDialog(it) },
            onAddTeamsClick = { showAddTeamsDialog(it) }
        )

        binding.recyclerTournaments.layoutManager = LinearLayoutManager(this)
        binding.recyclerTournaments.adapter = tournamentAdapter

        binding.btnCreateTournament.setOnClickListener {
            showCreateDialog()
        }
        observeData()
    }

    private fun showCreateDialog() {
        val dialogBinding = DialogAddTournamentBinding.inflate(layoutInflater)
        val formats = listOf("Single Elimination", "Double Elimination", "Round Robin")

        val textColor = ContextCompat.getColor(this, R.color.primary_text)
        val bgColor = ContextCompat.getColor(this, R.color.item_background)

        // spinner with light text on the dark card
        val adapter = object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, formats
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
        dialogBinding.spinnerFormat.adapter = adapter

        dialogBinding.etStartDate.setOnClickListener { pickDate(dialogBinding.etStartDate) }
        dialogBinding.etEndDate.setOnClickListener { pickDate(dialogBinding.etEndDate) }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        // show the card's rounded corners instead of the default dialog box
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.etName.text.toString().trim()
            val game = dialogBinding.etGame.text.toString().trim()
            val start = dialogBinding.etStartDate.text.toString()
            val end = dialogBinding.etEndDate.text.toString()
            val maxTeams = dialogBinding.etMaxTeams.text.toString().toIntOrNull() ?: 16

            when {
                name.isEmpty() -> { dialogBinding.etName.error = "Enter a name"; return@setOnClickListener }
                game.isEmpty() -> { dialogBinding.etGame.error = "Enter a game"; return@setOnClickListener }
                start.isEmpty() || end.isEmpty() -> { toast("Pick start and end dates"); return@setOnClickListener }
                end < start -> { toast("End date must be after start date"); return@setOnClickListener }
                maxTeams < 2 -> { toast("A tournament needs at least 2 teams"); return@setOnClickListener }
            }

            db.tournamentDAO().insertTournament(
                Tournament(
                    tournamentName = name,
                    game = game,
                    format = dialogBinding.spinnerFormat.selectedItem as String,
                    startDate = start,
                    endDate = end,
                    maxTeams = maxTeams,
                    status = "Upcoming"
                )
            )
            toast("Tournament created")
            dialog.dismiss()   // the list updates itself through LiveData
        }

        dialog.show()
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

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun observeData() {
        db.tournamentDAO().getAllTournaments().observe(this) { list ->
            tournaments = ArrayList(list)
            tournamentAdapter.updateData(tournaments, tournamentTeams)
        }

        db.tournamentTeamDAO().getAllTournamentTeams().observe(this) { list ->
            tournamentTeams = ArrayList(list)
            tournamentAdapter.updateData(tournaments, tournamentTeams)
        }

        db.teamDAO().getAllTeams().observe(this) { list ->
            teams = ArrayList(list)
        }

        db.matchDAO().getAllMatches().observe(this) { list ->
            matches = ArrayList(list)
        }
    }

    private fun showAddTeamsDialog(tournament: Tournament) {
        val registeredIds = tournamentTeams
            .filter { it.tournamentId == tournament.tournamentId }
            .map { it.teamId }
            .toSet()

        val slotsLeft = tournament.maxTeams - registeredIds.size
        val available = teams.filter { it.teamId !in registeredIds }

        if (slotsLeft <= 0) { toast("This tournament is full"); return }
        if (available.isEmpty()) { toast("All teams are already registered"); return }

        val d = DialogAddTeamsBinding.inflate(layoutInflater)
        d.tvDialogTitle.text = tournament.tournamentName
        d.tvSlots.text = "Select up to $slotsLeft team(s)"

        val textColor = ContextCompat.getColor(this, R.color.primary_text)
        d.listTeams.adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            available.map { it.teamName }
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(textColor)
                return v
            }
        }

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        d.btnCancel.setOnClickListener { dialog.dismiss() }

        d.btnSave.setOnClickListener {
            val selected = available.filterIndexed { i, _ -> d.listTeams.isItemChecked(i) }

            when {
                selected.isEmpty() -> { toast("Select at least one team"); return@setOnClickListener }
                selected.size > slotsLeft -> { toast("Only $slotsLeft slot(s) left"); return@setOnClickListener }
            }

            selected.forEach {
                db.tournamentTeamDAO().registerTeam(TournamentTeam(tournament.tournamentId, it.teamId))
            }
            toast("${selected.size} team(s) added")
            dialog.dismiss()   // the card's team count updates through LiveData
        }

        dialog.show()
    }

    private fun showTournamentDialog(tournament: Tournament) {
        val d = DialogTournamentDetailBinding.inflate(layoutInflater)

        val registered = tournamentTeams.count { it.tournamentId == tournament.tournamentId }
        d.tvDetailTitle.text = tournament.tournamentName
        d.tvDetailInfo.text =
            "${tournament.game} • ${tournament.format} • $registered/${tournament.maxTeams} teams"

        val tournamentMatches = matches.filter { it.tournamentId == tournament.tournamentId }

        val matchAdapter = MatchAdapter(this, ArrayList())
        d.recyclerTournamentMatches.layoutManager = LinearLayoutManager(this)
        d.recyclerTournamentMatches.adapter = matchAdapter
        matchAdapter.updateData(tournamentMatches, teams)

        if (tournamentMatches.isEmpty()) {
            d.tvNoMatches.visibility = View.VISIBLE
            d.recyclerTournamentMatches.visibility = View.GONE
        }

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        d.btnClose.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}