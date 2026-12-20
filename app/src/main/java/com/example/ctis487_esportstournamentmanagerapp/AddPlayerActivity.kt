package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_esportstournamentmanagerapp.classes.Player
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

            existingPlayer = db.playerDAO().getPlayerById(playerId)

            existingPlayer?.let { player ->

                binding.etPlayerName.setText(player.playerName)
                binding.etGamerTag.setText(player.gamerTag)
                binding.etPlayerRole.setText(player.role)

                binding.toolbar.title = "Edit Player"
                binding.tvSubHeading.text = "Update Player Details"
                binding.btnSavePlayer.text = "Save Changes"

                // delete button only shows when editing an already existing player
                binding.btnDeletePlayer.visibility = View.VISIBLE
            }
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

        // Create Player object
        val player = Player(
            playerId = existingPlayer?.playerId ?: 0,
            playerName = playerName,
            gamerTag = gamerTag,
            role = role,
            teamId = existingPlayer?.teamId ?: teamId,
            matchesPlayed = existingPlayer?.matchesPlayed ?: 0,
            wins = existingPlayer?.wins ?: 0,
            rating = existingPlayer?.rating ?: 0.0
        )

        if (existingPlayer == null) {
            // Insert player into Room
            db.playerDAO().insertPlayer(player)

            Toast.makeText(
                this,
                "Player added successfully!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            // Update existing player
            db.playerDAO().updatePlayer(player)

            Toast.makeText(
                this,
                "Player updated successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }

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
        Toast.makeText(
            this,
            getString(R.string.player_deleted),
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}