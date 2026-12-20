package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import com.bumptech.glide.Glide
import android.content.Intent
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.TeamDetailActivity
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemTeamBinding
import kotlin.math.abs

class TeamAdapter(
    private val context: Context,
    private val teams: ArrayList<Team>,
    private val onSwipeDelete: (Team) -> Unit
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
        enableSwipeDelete(holder.itemView) { onSwipeDelete(team) }
    }

    override fun getItemCount(): Int { // tells RecyclerView how many teams exist
        return teams.size
    }

    // Team ViewHolder
    class TeamViewHolder(
        private val binding: ItemTeamBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(team: Team) {
            Glide.with(binding.imgTeamLogo)
                .load(team.img)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.imgTeamLogo)
            binding.tvTeamName.text = team.teamName
            binding.tvTeamGame.text = team.game
            binding.tvTeamRegion.text = team.region ?: "Region not specified"
            binding.tvTeamRecord.text = "${team.wins} Wins · ${team.losses} Losses"
        }
    }
}

// Shared by the three management lists. Leave the card in place until Room confirms deletion.
fun enableSwipeDelete(card: View, onSwipe: () -> Unit) {
    val detector = GestureDetector(card.context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onSingleTapUp(e: MotionEvent): Boolean = card.performClick()

        override fun onFling(start: MotionEvent?, end: MotionEvent, vx: Float, vy: Float): Boolean {
            if (start == null) return false
            val distance = start.x - end.x
            if (distance > card.width / 4 && distance > abs(start.y - end.y) && vx < 0) {
                onSwipe()
                return true
            }
            return false
        }
    })
    card.setOnTouchListener { _, event -> detector.onTouchEvent(event) }
}
