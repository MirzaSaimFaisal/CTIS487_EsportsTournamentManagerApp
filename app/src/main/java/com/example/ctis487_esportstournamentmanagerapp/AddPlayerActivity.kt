package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_esportstournamentmanagerapp.data.Player
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityAddPlayerBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AddPlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPlayerBinding
    private lateinit var db: AppDatabase

    private var teamId = -1
    private var existingPlayer: Player? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize database
        db = AppDatabase.getDB(this)

        // Get selected team's ID
        teamId = intent.getIntExtra("teamId", -1)

        if (teamId == -1) {
            Toast.makeText(this, "Team ID Inaccurate", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val playerId = intent.getIntExtra("playerId", -1)

        if (playerId != -1) {

            val player = db.playerDAO().getPlayerById(playerId)
            if (player == null) {
                finish()
                return
            }
            existingPlayer = player

            if (savedInstanceState == null) {
                binding.etPlayerName.setText(player.playerName)
                binding.etGamerTag.setText(player.gamerTag)
                binding.etPlayerRole.setText(player.role)
            }
            binding.toolbar.title = "Edit Player"
            binding.tvSubHeading.text = "Update Player Details"
            binding.btnSavePlayer.text = "Save Changes"

            // delete button only shows when editing an already existing player
            binding.btnDeletePlayer.visibility = View.VISIBLE
        }

        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Cancel button
        binding.btnCancel.setOnClickListener {
            finish()
        }

        // Save button
        binding.btnSavePlayer.setOnClickListener {
            savePlayer()
        }

        // Delete button
        binding.btnDeletePlayer.setOnClickListener {
            confirmDeletePlayer()
        }
    }

    private fun savePlayer() {
        // Get user input
        val playerName = binding.etPlayerName.text.toString().trim()
        val gamerTag = binding.etGamerTag.text.toString().trim()
        val role = binding.etPlayerRole.text.toString().trim()

        // Validate player name
        if (playerName.isEmpty()) {
            Toast.makeText(this, "Enter player name", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate gamer tag
        if (gamerTag.isEmpty()) {
            Toast.makeText(this, "Enter gamer tag", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate player role
        if (role.isEmpty()) {
            Toast.makeText(this, "Enter player role", Toast.LENGTH_SHORT).show()
            return
        }

        val player = (existingPlayer ?: Player(teamId = teamId)).copy(
            playerName = playerName,
            gamerTag = gamerTag,
            role = role
        )
        if (existingPlayer == null) {
            db.playerDAO().insertPlayer(player)
        } else {
            db.playerDAO().updatePlayer(player)
        }
        Toast.makeText(this, "Player saved", Toast.LENGTH_SHORT).show()
        finish()
    }

    // Deletion + Confirmation of deletion
    private fun confirmDeletePlayer() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_player_title)
            .setMessage(R.string.delete_player_message)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                deletePlayer()
            }
            .show()
    }

    private fun deletePlayer() {
        val player = existingPlayer ?: return

        db.playerDAO().deletePlayer(player)
        getSharedPreferences("deleted", MODE_PRIVATE).edit()
            .putBoolean("player" + player.playerId, true).apply()
        Toast.makeText(this, R.string.player_deleted, Toast.LENGTH_SHORT).show()
        finish()
    }
}