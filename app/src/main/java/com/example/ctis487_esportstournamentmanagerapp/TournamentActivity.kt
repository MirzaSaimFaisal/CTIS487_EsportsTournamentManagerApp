package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogTournamentDetailBinding
import android.app.DatePickerDialog
import android.os.Bundle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.DialogAddTeamsBinding

class TournamentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTournamentBinding
    private lateinit var db: AppDatabase
    private lateinit var tournamentAdapter: TournamentAdapter

    private var tournaments = ArrayList<Tournament>()
    private var tournamentTeams = ArrayList<TournamentTeam>()
    private var teams = ArrayList<Team>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTournamentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDB(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        tournamentAdapter = TournamentAdapter(
            this, arrayListOf(),
            onSwipeDelete = { tournament, itemView ->
                showDeleteConfirmation(tournament, itemView)
            },
            onTournamentClick = { showTournamentDetail(it) },
            onAddTeams = { showAddTeamsDialog(it) }
        )
        binding.recyclerTournaments.layoutManager = LinearLayoutManager(this)
        binding.recyclerTournaments.adapter = tournamentAdapter

        binding.btnCreateTournament.setOnClickListener {
            showCreateDialog()
        }
        observeData()

        if (savedInstanceState == null && intent.hasExtra("tournamentId")) {
            val id = intent.getIntExtra("tournamentId", 0)
            val tournament = db.tournamentDAO().getTournamentById(id)
            if (tournament != null) showTournamentDetail(tournament)
        }
    }

    private fun showDeleteConfirmation(
        tournament: Tournament,
        itemView: View
    ) {

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Tournament?")
            .setMessage("Are you sure you want to delete ${tournament.tournamentName} and all its matches and registrations?")
            .setPositiveButton("Delete") { _, _ ->
                db.deleteTournament(this, tournament)
            }
            .setNegativeButton("Cancel") { _, _ ->
                restoreTournamentCard(itemView)
            }
            .setOnCancelListener {
                restoreTournamentCard(itemView)
            }
            .show()
    }

    private fun restoreTournamentCard(itemView: View) {

        itemView.animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(200)
            .start()
    }

    private fun showTournamentDetail(tournament: Tournament) {
        val d = DialogTournamentDetailBinding.inflate(layoutInflater)
        d.tvDetailTitle.text = tournament.tournamentName
        d.tvDetailInfo.text = tournament.game + " - " + tournament.format

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        d.btnClose.setOnClickListener { dialog.dismiss() }

        val adapter = MatchAdapter(this, arrayListOf()) { match ->
            startActivity(Intent(this, MatchActivity::class.java).putExtra("matchId", match.matchId))
        }
        d.recyclerTournamentMatches.layoutManager = LinearLayoutManager(this)
        d.recyclerTournamentMatches.adapter = adapter
        dialog.show()

        val matches = db.matchDAO().getMatchesByTournament(tournament.tournamentId)
        val allTeams = db.teamDAO().getAllTeams()
        matches.observe(dialog) { list ->
            d.tvNoMatches.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            d.recyclerTournamentMatches.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            adapter.updateData(list, allTeams.value ?: emptyList())
        }
        allTeams.observe(dialog) { list ->
            adapter.updateData(matches.value ?: emptyList(), list)
        }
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

            val tournament = Tournament(
                tournamentName = name,
                game = game,
                format = dialogBinding.spinnerFormat.selectedItem as String,
                startDate = start,
                endDate = end,
                maxTeams = maxTeams,
                status = "Upcoming"
            )
            db.tournamentDAO().insertTournament(tournament)
            toast("Tournament created")
            dialog.dismiss()
        }

        dialog.show()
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
    }

    private fun showAddTeamsDialog(tournament: Tournament) {
        val registeredIds = db.tournamentTeamDAO().registeredIds(tournament.tournamentId)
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

            for (team in selected) {
                db.tournamentTeamDAO().registerTeam(TournamentTeam(tournament.tournamentId, team.teamId))
            }
            toast("Team registration saved")
            dialog.dismiss()
        }

        dialog.show()
    }
}