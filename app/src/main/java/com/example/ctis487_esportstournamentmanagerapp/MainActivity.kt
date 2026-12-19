package com.example.ctis487_esportstournamentmanagerapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.TournamentAdapter
import com.example.ctis487_esportstournamentmanagerapp.classes.*
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var bindingMain : ActivityMainBinding
    lateinit var db: AppDatabase

    lateinit var matchAdapter: MatchAdapter
    lateinit var tournamentAdapter: TournamentAdapter

    private var currentMatches = arrayListOf<Match>()
    private var currentTeams = arrayListOf<Team>()
    private var currentTournaments = arrayListOf<Tournament>()
    private var currentTournamentTeams = arrayListOf<TournamentTeam>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(bindingMain.root)

        bindingMain.recyclerMatches.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        bindingMain.recyclerTournaments.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        db = AppDatabase.getDB(this)

        insertSampleData()
        insertSamplePlayers()

        matchAdapter = MatchAdapter(this, arrayListOf())
        bindingMain.recyclerMatches.adapter = matchAdapter

        observeMatchData()

        tournamentAdapter = TournamentAdapter(this, arrayListOf())
        bindingMain.recyclerTournaments.adapter = tournamentAdapter

        observeTournamentData()

        bindingMain.btnManageTeams.setOnClickListener {

            val intent = Intent(this, TeamActivity::class.java)

            startActivity(intent)
        }
    }


    private fun insertSampleData() {

        // Check whether sample data already exists
        if (db.teamDAO().getTeamCount() > 0) {
            return
        }

        // 1. CREATE TEAMS

        val team1 = Team(
            teamId = 1,
            teamName = "Team Liquid",
            game = "Valorant",
            region = "Europe",
            wins = 12,
            losses = 3
        )

        val team2 = Team(
            teamId = 2,
            teamName = "Fnatic",
            game = "Valorant",
            region = "Europe",
            wins = 9,
            losses = 4
        )

        val team3 = Team(
            teamId = 3,
            teamName = "T1",
            game = "Valorant",
            region = "Asia",
            wins = 15,
            losses = 2
        )

        db.teamDAO().insertTeam(team1)
        db.teamDAO().insertTeam(team2)
        db.teamDAO().insertTeam(team3)


        // 2. CREATE TOURNAMENT

        val tournament = Tournament(
            tournamentId = 1,
            tournamentName = "Bilkent Esports Championship",
            game = "Valorant",
            format = "Single Elimination",
            startDate = "2026-12-17",
            endDate = "2026-12-25",
            maxTeams = 16,
            status = "Ongoing"
        )

        db.tournamentDAO().insertTournament(tournament)


        // 3. REGISTER TEAMS

        db.tournamentTeamDAO().registerTeam(
            TournamentTeam(1, 1)
        )

        db.tournamentTeamDAO().registerTeam(
            TournamentTeam(1, 2)
        )

        db.tournamentTeamDAO().registerTeam(
            TournamentTeam(1, 3)
        )


        // 4. CREATE MATCHES

        val match1 = Match(
            matchId = 1,
            tournamentId = 1,
            teamAId = 1,
            teamBId = 2,
            scoreA = 2,
            scoreB = 1,
            winnerTeamId = 1,
            round = "Semi-final",
            matchDate = "2026-12-18",
            status = "Completed"
        )

        val match2 = Match(
            matchId = 2,
            tournamentId = 1,
            teamAId = 1,
            teamBId = 3,
            scoreA = 0,
            scoreB = 0,
            winnerTeamId = null,
            round = "Final",
            matchDate = "2026-12-25",
            status = "Upcoming"
        )

        db.matchDAO().insertMatch(match1)
        db.matchDAO().insertMatch(match2)
    }


    private fun insertSamplePlayers() {

        // Prevent duplicate sample players
        if (db.playerDAO().getPlayerCount() > 0) {
            return
        }

        // TEAM LIQUID (teamId = 1)

        val player1 = Player(
            playerName = "Alex Carter",
            gamerTag = "Aero",
            role = "Duelist",
            teamId = 1,
            matchesPlayed = 20,
            wins = 15,
            rating = 1.35
        )

        val player2 = Player(
            playerName = "Ryan Lee",
            gamerTag = "Vex",
            role = "Controller",
            teamId = 1,
            matchesPlayed = 20,
            wins = 13,
            rating = 1.21
        )

        val player3 = Player(
            playerName = "Noah Kim",
            gamerTag = "Pulse",
            role = "Initiator",
            teamId = 1,
            matchesPlayed = 20,
            wins = 12,
            rating = 1.18
        )


        // FNATIC (teamId = 2)

        val player4 = Player(
            playerName = "Luca Rossi",
            gamerTag = "Blitz",
            role = "Duelist",
            teamId = 2,
            matchesPlayed = 18,
            wins = 14,
            rating = 1.42
        )

        val player5 = Player(
            playerName = "Daniel Smith",
            gamerTag = "Shadow",
            role = "Sentinel",
            teamId = 2,
            matchesPlayed = 18,
            wins = 12,
            rating = 1.25
        )

        val player6 = Player(
            playerName = "Ethan Park",
            gamerTag = "Ghost",
            role = "Controller",
            teamId = 2,
            matchesPlayed = 18,
            wins = 11,
            rating = 1.15
        )


        // T1 (teamId = 3)

        val player7 = Player(
            playerName = "Min Park",
            gamerTag = "Kairo",
            role = "Duelist",
            teamId = 3,
            matchesPlayed = 22,
            wins = 17,
            rating = 1.48
        )

        val player8 = Player(
            playerName = "James Wilson",
            gamerTag = "Frost",
            role = "Initiator",
            teamId = 3,
            matchesPlayed = 22,
            wins = 15,
            rating = 1.29
        )

        val player9 = Player(
            playerName = "Oliver Chen",
            gamerTag = "Nova",
            role = "Sentinel",
            teamId = 3,
            matchesPlayed = 22,
            wins = 14,
            rating = 1.22
        )


        // Insert players into database

        db.playerDAO().insertPlayer(player1)
        db.playerDAO().insertPlayer(player2)
        db.playerDAO().insertPlayer(player3)

        db.playerDAO().insertPlayer(player4)
        db.playerDAO().insertPlayer(player5)
        db.playerDAO().insertPlayer(player6)

        db.playerDAO().insertPlayer(player7)
        db.playerDAO().insertPlayer(player8)
        db.playerDAO().insertPlayer(player9)
    }



    private fun observeMatchData() {
        db.matchDAO().getAllMatches().observe(this) { matches ->
            currentMatches = ArrayList(matches)

            matchAdapter.updateData(
                currentMatches,
                currentTeams
            )
        }

        db.teamDAO().getAllTeams().observe(this) { teams ->
            currentTeams = ArrayList(teams)

            matchAdapter.updateData(
                currentMatches,
                currentTeams
            )
        }
    }

    private fun observeTournamentData() {
        db.tournamentDAO().getAllTournaments().observe(this) { tournaments ->
            currentTournaments = ArrayList(tournaments)

            tournamentAdapter.updateData(
                currentTournaments,
                currentTournamentTeams
            )
        }

        db.tournamentTeamDAO().getAllTournamentTeams().observe(this) { tournamentTeams ->
            currentTournamentTeams = ArrayList(tournamentTeams)

            tournamentAdapter.updateData(
                currentTournaments,
                currentTournamentTeams
            )
        }
    }
}