package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import android.os.Bundle
import android.view.View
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
        //teamAdapter = TeamAdapter(this, arrayListOf())
        teamAdapter = TeamAdapter(this, arrayListOf()) { team, itemView ->
            showDeleteConfirmation(team, itemView)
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

    private fun showDeleteConfirmation(team: Team, itemView: View) {

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Team?")
            .setMessage("Are you sure you want to delete ${team.teamName}?")
            .setPositiveButton("Delete") { _, _ ->

                // Remove player assignments
                db.playerDAO().removePlayersFromTeam(team.teamId)

                // Remove tournament registrations
                db.tournamentTeamDAO()
                    .unregisterTeamFromAllTournaments(team.teamId)

                // Delete team
                db.teamDAO().deleteTeam(team)
            }
            .setNegativeButton("Cancel") { _, _ ->
                restoreTeamCard(itemView)
            }
            .setOnCancelListener {
                restoreTeamCard(itemView)
            }
            .show()
    }

    private fun restoreTeamCard(itemView: View) {

        itemView.animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(200)
            .start()
    }
}