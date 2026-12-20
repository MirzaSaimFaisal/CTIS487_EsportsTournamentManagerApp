package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.content.Context
import com.bumptech.glide.Glide
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.AddPlayerActivity
import com.example.ctis487_esportstournamentmanagerapp.data.Player
import com.example.ctis487_esportstournamentmanagerapp.databinding.ItemPlayerBinding

class PlayerAdapter(
    private val context: Context,
    private val players: ArrayList<Player>
) : RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder>() {

    // update the data displayed by RecyclerView
    fun updateData(newPlayers: List<Player>) {
        players.clear()
        players.addAll(newPlayers)

        notifyDataSetChanged()
    }

    // create viewholder
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PlayerViewHolder {
        val binding = ItemPlayerBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )

        return PlayerViewHolder(binding)
    }

    // display player information
    override fun onBindViewHolder(
        holder: PlayerViewHolder,
        position: Int
    ) {
        val player = players[position]

        holder.bind(player)

        holder.itemView.setOnClickListener {
            val intent = Intent(context, AddPlayerActivity::class.java)

            intent.putExtra("playerId", player.playerId)
            intent.putExtra("teamId", player.teamId ?: -1)

            context.startActivity(intent)
        }
    }

    // returns number of players
    override fun getItemCount(): Int {
        return players.size
    }

    // player ViewHolder
    class PlayerViewHolder(
        private val binding: ItemPlayerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(player: Player) {

            binding.tvPlayerGamerTag.text = player.gamerTag
            binding.tvPlayerName.text = player.playerName
            binding.tvPlayerRole.text = player.role
            binding.tvPlayerRating.text =
                String.format("%.2f", player.rating)

            Glide.with(binding.imgPlayer)
                .load(player.img)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.imgPlayer)
        }
    }
}