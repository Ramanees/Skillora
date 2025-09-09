package com.example.skillora

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class SwapMatchAdapter(
    private val matches: List<SwapMatch>,
    private val onCardClicked: (SwapMatch) -> Unit,
    private val onSwapClicked: (SwapMatch) -> Unit
) : RecyclerView.Adapter<SwapMatchAdapter.SwapMatchViewHolder>() {

    // This class holds the views for a single card.
    inner class SwapMatchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // --- FIX 1: Added the ImageView for the avatar ---
        // Make sure the ID R.id.ivAvatar matches the ID in your card_layout.xml
        private val ivAvatar: ImageView = itemView.findViewById(R.id.imgAvatar)
        private val tvCourseName: TextView = itemView.findViewById(R.id.tvCourseName)
        private val tvInstructorName: TextView = itemView.findViewById(R.id.tvInstructorName)
        private val tvDomainName: TextView = itemView.findViewById(R.id.tvDomainName)
        private val btnSwap: Button = itemView.findViewById(R.id.btnswap)

        // --- FIX 2: All binding logic is now inside this single function ---
        fun bind(match: SwapMatch) {
            // Set text data
            tvCourseName.text = match.course_name
            tvInstructorName.text = match.instructor_name
            tvDomainName.text = match.domain_name

            // Use Glide to load the image
            Glide.with(itemView.context)
                .load(match.avatar_url)
                .placeholder(R.drawable.ic_profile) // Optional placeholder
                .error(R.drawable.ic_profile)       // Optional error image
                .circleCrop()                                   // Optional: for circular images
                .into(ivAvatar)

            // Set click listeners
            itemView.setOnClickListener { onCardClicked(match) }
            btnSwap.setOnClickListener { onSwapClicked(match) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SwapMatchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_layout, parent, false)
        return SwapMatchViewHolder(view)
    }

    override fun getItemCount(): Int = matches.size

    // --- FIX 3: Cleaned up onBindViewHolder to be just one line ---
    override fun onBindViewHolder(holder: SwapMatchViewHolder, position: Int) {
        // This is the only line you need here.
        // It gets the correct match and calls the bind function to set up the view.
        holder.bind(matches[position])
    }
}