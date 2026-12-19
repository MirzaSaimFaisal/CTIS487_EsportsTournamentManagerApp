package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.TeamAdapter
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityTeamsBinding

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
        teamAdapter = TeamAdapter(this, arrayListOf())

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
}