package com.example.ctis487_esportstournamentmanagerapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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

        // retrieving selected team
        val team = db.teamDAO().getTeamById(teamId)

        if (team == null) {
            Toast.makeText(this,
                "There is NO Team with this ID",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // display team info
        binding.tvTeamName.text = team.teamName
        binding.tvTeamRank.text = "${team.game} · ${team.region ?: "Region not specified"}"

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

    private fun loadTeamInformation() {
        val team = db.teamDAO().getTeamById(teamId)

        if (team == null) {
            finish()
            return
        }

        binding.tvTeamName.text = team.teamName

        binding.tvTeamRank.text =
            "${team.game} · ${team.region ?: "Region not specified"}"
    }

    // when the editing Activity closes, the details screen reloads the latest information
    override fun onResume() {
        super.onResume()

        if (::db.isInitialized && teamId != -1) {
            loadTeamInformation()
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
        // remove players from the team
        db.playerDAO().removePlayersFromTeam(teamId)
        // remove tournament registrations
        db.tournamentTeamDAO()
            .unregisterTeamFromAllTournaments(teamId)
        // retrieve the team

        val team = db.teamDAO().getTeamById(teamId)
        // delete the team
        if (team != null) {
            db.teamDAO().deleteTeam(team)
            Toast.makeText(
                this,
                getString(R.string.team_deleted),
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}