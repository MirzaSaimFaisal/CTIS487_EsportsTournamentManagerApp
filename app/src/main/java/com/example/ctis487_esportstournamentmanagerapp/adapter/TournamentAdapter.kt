package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.R
import com.example.ctis487_esportstournamentmanagerapp.data.Tournament
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemTournamentBinding

class TournamentAdapter(
    val context: Context,
    val tournaments: ArrayList<Tournament>,
    private val onTournamentClick: (Tournament) -> Unit = {},
    private val onAddTeamsClick: ((Tournament) -> Unit)? = null
) : RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder>() {

    private val tournamentTeams = ArrayList<TournamentTeam>()
    // TournamentTeam table stores tournament registrations

    // Update the data displayed by RecyclerView
    fun updateData(
        newTournaments: List<Tournament>,
        newTournamentTeams: List<TournamentTeam>
    ) {
        tournaments.clear()
        tournaments.addAll(newTournaments)

        tournamentTeams.clear()
        tournamentTeams.addAll(newTournamentTeams)

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TournamentViewHolder {
        val binding = ItemTournamentBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )

        return TournamentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TournamentViewHolder,
        position: Int
    ) {
        val tournament = tournaments[position]

        // counts how many teams have registered for a particular tournament
        val registeredCount = tournamentTeams.count {
            it.tournamentId == tournament.tournamentId
        }

        holder.bind(tournament, registeredCount)

        holder.itemView.setOnClickListener { onTournamentClick(tournament) }

        if (onAddTeamsClick == null) {
            holder.addTeamsButton.visibility = View.GONE
        } else {
            holder.addTeamsButton.visibility = View.VISIBLE
            holder.addTeamsButton.setOnClickListener { onAddTeamsClick.invoke(tournament) }
        }
    }

    override fun getItemCount(): Int {
        return tournaments.size
    }


    // Tournament ViewHolder
    class TournamentViewHolder(
        private val binding: ItemTournamentBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        val addTeamsButton = binding.btnAddTeams
        fun bind(tournament: Tournament, registeredCount: Int) {

            binding.tvTournamentName.text =
                tournament.tournamentName

            binding.tvGameName.text =
                tournament.game

            binding.tvTournamentStatus.text =
                tournament.status

            binding.tvRegisteredTeams.text =
                binding.root.context.getString(
                    R.string.register,
                    registeredCount,
                    tournament.maxTeams
                )
        }
    }
}