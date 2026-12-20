package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.MatchActivity
import com.example.ctis487_esportstournamentmanagerapp.data.Match
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemMatchCompletedBinding
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemMatchUpcomingBinding
import kotlin.math.abs

class MatchAdapter(
    val context: Context,
    val matches: ArrayList<Match>,
    private val onSwipeDelete: (Match, View) -> Unit = { _, _ -> }
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val teams = ArrayList<Team>()

    companion object {
        const val TYPE_UPCOMING = 0
        const val TYPE_COMPLETED = 1
    }

    fun updateData(newMatches: List<Match>, newTeams: List<Team>) {
        matches.clear()
        matches.addAll(newMatches)

        teams.clear()
        teams.addAll(newTeams)

        notifyDataSetChanged()
    }

    // Upcoming has no scores; Completed and Live use the card with scores
    override fun getItemViewType(position: Int): Int {
        return if (matches[position].status == "Upcoming") {
            TYPE_UPCOMING
        } else {
            TYPE_COMPLETED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)

        return if (viewType == TYPE_COMPLETED) {
            val binding = ItemMatchCompletedBinding.inflate(inflater, parent, false)
            CompletedMatchViewHolder(binding)
        } else {
            val binding = ItemMatchUpcomingBinding.inflate(inflater, parent, false)
            UpcomingMatchViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val match = matches[position]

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

        var isSwiping = false

        // Normal card click
        holder.itemView.setOnClickListener {
            if (!isSwiping) {
                val activity = context as MatchActivity
                activity.showMatchDetail(match)
            }
        }

        // Detect swipe gesture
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

                        if (
                            distanceX > 100 &&
                            distanceX > distanceY &&
                            velocityX < -1000
                        ) {
                            isSwiping = true

                            holder.itemView.animate()
                                .translationX(-holder.itemView.width.toFloat())
                                .alpha(0f)
                                .setDuration(200)
                                .withEndAction {
                                    onSwipeDelete(match, holder.itemView)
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

    override fun getItemCount(): Int {
        return matches.size
    }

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