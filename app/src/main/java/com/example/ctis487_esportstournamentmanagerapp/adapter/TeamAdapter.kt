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
    private val onSwipeDelete: (Team, View) -> Unit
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
        holder.itemView.animate().cancel()
        holder.itemView.translationX = 0f
        holder.itemView.alpha = 1f
        var isSwiping = false

        holder.bind(team)

        holder.itemView.setOnClickListener {
            if (!isSwiping) {
                val intent = Intent(context, TeamDetailActivity::class.java)

                intent.putExtra("teamId", team.teamId)
                context.startActivity(intent)
            }
        }

        // gestureDetector for each team card
        val gestureDetector = GestureDetector(
            context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (e1 != null) {
                        val distanceX = e1.x - e2.x
                        val distanceY = abs(e1.y - e2.y)

                        // detect swipe towards left
                        if (distanceX > 100 && distanceX > distanceY && velocityX < -1000) {
                            isSwiping = true
                            holder.itemView.animate()
                                .translationX(-holder.itemView.width.toFloat())
                                .alpha(0f)
                                .setDuration(200)
                                .withEndAction {
                                    onSwipeDelete(team, holder.itemView)
                                    isSwiping = false
                                }
                                .start()

                            return true
                        }
                    }

                    return false
                }
            }
        )

        holder.itemView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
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
