package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.TeamDetailActivity
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemTeamBinding

class TeamAdapter(
    private val context: Context,
    private val teams: ArrayList<Team>
) : RecyclerView.Adapter<TeamAdapter.TeamViewHolder>() {

    fun updateData(newTeams: List<Team>) { // receives teams from Room
        teams.clear()
        teams.addAll(newTeams)

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder( // creates the team card
        parent: ViewGroup,
        viewType: Int
    ): TeamViewHolder {
        val binding = ItemTeamBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )

        return TeamViewHolder(binding)
    }

    override fun onBindViewHolder( // fills the card with team information
        holder: TeamViewHolder,
        position: Int
    ) {
        val team = teams[position]

        holder.bind(team)

        holder.itemView.setOnClickListener {
            val intent = Intent(context, TeamDetailActivity::class.java)

            intent.putExtra("teamId", team.teamId)

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int { // tells RecyclerView how many teams exist
        return teams.size
    }

    // Team ViewHolder
    class TeamViewHolder(
        private val binding: ItemTeamBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(team: Team) {
            binding.tvTeamName.text = team.teamName
            binding.tvTeamGame.text = team.game
            binding.tvTeamRegion.text = team.region ?: "Region not specified"
            binding.tvTeamRecord.text = "${team.wins} Wins · ${team.losses} Losses"
        }
    }
}