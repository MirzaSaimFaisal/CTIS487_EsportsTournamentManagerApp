package com.example.ctis487_esportstournamentmanagerapp

import android.app.AlertDialog
import android.content.Intent
import com.bumptech.glide.Glide
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.PlayerAdapter
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityTeamdetailsBinding

class TeamDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeamdetailsBinding
    private lateinit var playerAdapter: PlayerAdapter
    private lateinit var db: AppDatabase

    private var teamId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTeamdetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // initializing db
        db = AppDatabase.getDB(this)

        // get selected team ID
        teamId = intent.getIntExtra("teamId", -1)

        if (teamId == -1) {
            Toast.makeText(this,
                "The ID is incorrect!",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        db.teamDAO().observeTeam(teamId).observe(this) { team ->
            if (team == null) {
                finish()
            } else {
                Glide.with(binding.imgTeamLogo)
                    .load(team.img)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(binding.imgTeamLogo)
                binding.tvTeamName.text = team.teamName
                binding.tvTeamRank.text = "${team.game} - ${team.region ?: "Region not specified"}"
            }
        }

        // setup player RecyclerView
        playerAdapter = PlayerAdapter(this, arrayListOf())

        binding.recyclerTeamPlayers.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.HORIZONTAL,
            false)

        binding.recyclerTeamPlayers.adapter = playerAdapter

        // retrieve players belonging to this team
        db.playerDAO().getPlayersByTeam(teamId).observe(this) { players ->
            playerAdapter.updateData(players)
        }

        // when edit button clicked
        binding.btnEditTeam.setOnClickListener {
            val intent = Intent(this, AddTeamActivity::class.java)

            intent.putExtra("teamId", teamId)

            startActivity(intent)
        }

        // when add player button clicked
        binding.btnAddPlayer.setOnClickListener {
            val intent = Intent(this, AddPlayerActivity::class.java)

            intent.putExtra("teamId", teamId)

            startActivity(intent)
        }

        binding.btnDeleteTeam.setOnClickListener {
            confirmDeleteTeam(teamId)
        }

        // handles the back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun confirmDeleteTeam(teamId: Int) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_team_title)
            .setMessage(R.string.delete_team_message)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                deleteTeam(teamId)
            }
            .show()
    }

    private fun deleteTeam(teamId: Int) {
        val team = db.teamDAO().getTeamById(teamId) ?: return
        db.deleteTeam(this, team)
        Toast.makeText(this, R.string.team_deleted, Toast.LENGTH_SHORT).show()
        finish()
    }
}
