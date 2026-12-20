package com.example.ctis487_esportstournamentmanagerapp.adapter

import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_esportstournamentmanagerapp.R
import com.example.ctis487_esportstournamentmanagerapp.data.Player

class MatchPlayerAdapter(private var players: List<Player> = emptyList()) :
    RecyclerView.Adapter<MatchPlayerAdapter.VH>() {

    class VH(val text: TextView) : RecyclerView.ViewHolder(text)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val tv = TextView(parent.context)
        tv.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        tv.gravity = Gravity.CENTER
        tv.textSize = 14f
        tv.setTextColor(ContextCompat.getColor(parent.context, R.color.primary_text))
        val pad = (4 * parent.resources.displayMetrics.density).toInt()
        tv.setPadding(0, pad, 0, pad)
        return VH(tv)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.text.text = players[position].playerName
    }

    override fun getItemCount() = players.size

    fun updateData(newPlayers: List<Player>) {
        players = newPlayers
        notifyDataSetChanged()
    }
}