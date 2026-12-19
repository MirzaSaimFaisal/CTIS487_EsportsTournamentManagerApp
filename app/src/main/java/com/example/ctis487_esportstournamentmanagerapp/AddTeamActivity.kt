package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityAddTeamBinding

class AddTeamActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTeamBinding
    private var existingTeam: Team? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // initialize View Binding
        binding = ActivityAddTeamBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // initialize database
        db = AppDatabase.getDB(this)

        // if team id already exists, retrieve that team from Room and populate the input fields
        val teamId = intent.getIntExtra("teamId", -1)

        if (teamId != -1) {
            existingTeam = db.teamDAO().getTeamById(teamId)

            existingTeam?.let { team ->

                binding.etTeamName.setText(team.teamName)
                binding.etRegion.setText(team.region ?: "")

                val games = resources.getStringArray(R.array.game_options)
                val position = games.indexOf(team.game)

                if (position >= 0) {
                    binding.spinnerGame.setSelection(position)
                }

                binding.btnSaveTeam.text = "Save Changes"
                binding.toolbar.title = "Edit Team"
            }
        }

        // back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // cancel button
        binding.btnCancel.setOnClickListener {
            finish()
        }

        // save button
        binding.btnSaveTeam.setOnClickListener {
            saveTeam()
        }
    }

    private fun saveTeam() {
        // get user input
        val teamName = binding.etTeamName.text.toString().trim()
        val game = binding.spinnerGame.selectedItem.toString()
        val region = binding.etRegion.text.toString().trim()

        // validate team name
        if (teamName.isEmpty()) {
            Toast.makeText(this, "Enter a team name", Toast.LENGTH_SHORT).show()
            return
        }

        // validate game selection
        if (game.isBlank() || game == "Select a game") {
            Toast.makeText(
                this,
                "Please select a game",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // create Team object
        val team = Team(
            teamId = existingTeam?.teamId ?: 0,
            teamName = teamName,
            game = game,
            region = region.ifEmpty { null },
            wins = existingTeam?.wins ?: 0,
            losses = existingTeam?.losses ?: 0
        )

        if (existingTeam == null) {
            // insert team into Room
            db.teamDAO().insertTeam(team)

            Toast.makeText(
                this,
                "Team created successfully!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            db.teamDAO().update(team)

            Toast.makeText(
                this,
                "Team updated successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // close Activity
        finish()
    }
}