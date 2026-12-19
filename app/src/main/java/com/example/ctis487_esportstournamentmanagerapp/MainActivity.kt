package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.adapter.MatchAdapter
import com.example.ctis487_esportstournamentmanagerapp.adapter.TournamentAdapter
import com.example.ctis487_esportstournamentmanagerapp.classes.Match
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.classes.Tournament
import com.example.ctis487_esportstournamentmanagerapp.classes.TournamentTeam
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

        matchAdapter = MatchAdapter(this, arrayListOf())
        bindingMain.recyclerMatches.adapter = matchAdapter

        observeMatchData()

        tournamentAdapter = TournamentAdapter(this, arrayListOf())
        bindingMain.recyclerTournaments.adapter = tournamentAdapter

        observeTournamentData()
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