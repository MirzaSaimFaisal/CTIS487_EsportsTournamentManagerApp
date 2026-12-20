package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.R
import com.example.ctis487_esportstournamentmanagerapp.data.Team
import com.example.ctis487_esportstournamentmanagerapp.data.Tournament
import com.example.ctis487_esportstournamentmanagerapp.data.TournamentTeam
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemTournamentBinding
import kotlin.math.abs

class TournamentAdapter(
    val context: Context,
    val tournaments: ArrayList<Tournament>,
    private val onTournamentClick: (Tournament) -> Unit = {},
    private val onSwipeDelete: (Tournament, View) -> Unit = { _, _ -> }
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

        var isSwiping = false

        holder.itemView.setOnClickListener {
            if (!isSwiping) {
                onTournamentClick(tournament)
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
                                    onSwipeDelete(tournament, holder.itemView)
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
        return tournaments.size
    }


    // Tournament ViewHolder
    class TournamentViewHolder(
        private val binding: ItemTournamentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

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