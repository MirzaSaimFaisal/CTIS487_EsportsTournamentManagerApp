package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.classes.Match
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemMatchCompletedBinding
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemMatchUpcomingBinding

class MatchAdapter (
    val context: Context,
    val matches: ArrayList<Match>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val teams = ArrayList<Team>()

    companion object {
        const val TYPE_UPCOMING = 0
        const val TYPE_COMPLETED = 1
    }

    // Update the data displayed by RecyclerView
    fun updateData(newMatches: List<Match>, newTeams: List<Team>) {
        matches.clear()
        matches.addAll(newMatches)

        teams.clear()
        teams.addAll(newTeams)

        notifyDataSetChanged()
    }

    // Decide which layout to use
    override fun getItemViewType(position: Int): Int {
        // checks the match status and decides which XML layout to use
        return if (matches[position].status == "Completed") {
            TYPE_COMPLETED
        } else {
            TYPE_UPCOMING
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)

        return if (viewType == TYPE_COMPLETED) { // inflate ItemMatchCompletedBinding for completed matches
            val binding = ItemMatchCompletedBinding.inflate(
                inflater, parent, false
            )

            CompletedMatchViewHolder(binding)
        } else {
            val binding = ItemMatchUpcomingBinding.inflate( // inflate ItemMatchUpcomingBinding for upcoming matches
                inflater, parent, false
            )

            UpcomingMatchViewHolder(binding)
        }
    }

    override fun onBindViewHolder( // fills the XML components with actual database information
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val match = matches[position] // our Match class stores teamAId and teamBId, not actual team names

        val teamAName = teams.find {
            it.teamId == match.teamAId
        }?.teamName ?: if (match.teamAId == 0) "TBD" else "Former team"

        val teamBName = teams.find {
            it.teamId == match.teamBId
        }?.teamName ?: if (match.teamBId == 0) "TBD" else "Former team"

        if (holder is UpcomingMatchViewHolder) {
            holder.bind(match, teamAName, teamBName)
        }

        if (holder is CompletedMatchViewHolder) {
            holder.bind(match, teamAName, teamBName)
        }
    }

    override fun getItemCount(): Int { // returns the number of matches in our list
        return matches.size
    }

    // Upcoming Match View Holder
    class UpcomingMatchViewHolder(
        private val binding: ItemMatchUpcomingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(match: Match, teamA: String, teamB: String) {

            binding.tvMatchStatus.text = match.status
            binding.tvMatchEvent.text = match.round

            binding.tvTeamAName.text = teamA
            binding.tvTeamBName.text = teamB

            binding.tvMatchDate.text = match.matchDate
        }
    }

    // Completed Match View Holder
    class CompletedMatchViewHolder(
        private val binding: ItemMatchCompletedBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(match: Match, teamA: String, teamB: String) {
            binding.tvMatchStatus.text = match.status
            binding.tvMatchEvent.text = match.round

            binding.tvTeamAName.text = teamA
            binding.tvTeamBName.text = teamB

            binding.tvScoreA.text = match.scoreA.toString()
            binding.tvScoreB.text = match.scoreB.toString()

            binding.tvMatchDate.text = match.matchDate
        }
    }
}