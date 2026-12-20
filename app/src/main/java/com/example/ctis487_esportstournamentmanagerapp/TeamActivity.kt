package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.TeamAdapter
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityTeamsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TeamActivity : AppCompatActivity() {

    lateinit var binding: ActivityTeamsBinding
    lateinit var db: AppDatabase
    lateinit var teamAdapter: TeamAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeamsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // initializing Room database
        db = AppDatabase.getDB(this)

        // setting up RecyclerView
        teamAdapter = TeamAdapter(this, arrayListOf()) { team ->
            showDeleteConfirmation(team)
        }

        binding.recyclerTeams.layoutManager = LinearLayoutManager(this)
        binding.recyclerTeams.adapter = teamAdapter

        // retrieving teams from database
        db.teamDAO().getAllTeams().observe(this) { teams ->
            teamAdapter.updateData(teams)
        }

        binding.btnAddTeam.setOnClickListener {
            val intent = Intent(this, AddTeamActivity::class.java)

            startActivity(intent)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showDeleteConfirmation(team: Team) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete team?")
            .setMessage("Delete ${team.teamName}? Its players will become unassigned.")
            .setPositiveButton("Delete") { _, _ -> db.deleteTeam(this, team) }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
