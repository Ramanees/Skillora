package com.example.skillora

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView

class SwapReceivedAdapter(
    private val requests: List<SwapRequest>,
    private val onAcceptClicked: (SwapRequest) -> Unit,
    private val onCardClicked: (SwapRequest) -> Unit,
    private val onDeclineClicked: (SwapRequest) -> Unit
) : RecyclerView.Adapter<SwapReceivedAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Find all the views from your activity_item_request_card.xml
        private val imgAvatar: ShapeableImageView = itemView.findViewById(R.id.imgAvatar)
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvRole: TextView = itemView.findViewById(R.id.tvRole)
        private val tvExperience: TextView = itemView.findViewById(R.id.tvExperienceValue)
        private val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
        private val btnDecline: Button = itemView.findViewById(R.id.btnDecline)
        // You can add a TextView for the course name to your XML if you want
        // private val tvCourseName: TextView = itemView.findViewById(R.id.tvCourseName)

        fun bind(request: SwapRequest) {
            // Now we populate all the views with the correct data
            tvName.text = request.course_name
            tvRole.text = "${request.sender_role} — " // Example: Musician —
            tvExperience.text = request.sender_experience // Example: Advanced
            // tvCourseName.text = request.course_name // Use this if you add a TextView for it

            Glide.with(itemView.context)
                .load(request.sender_avatar)
                .placeholder(R.drawable.sample_avatar_1) // Optional
                .into(imgAvatar)

            // Set the click listeners
            itemView.setOnClickListener { onCardClicked(request) }
            btnAccept.setOnClickListener { onAcceptClicked(request) }
            btnDecline.setOnClickListener { onDeclineClicked(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // This should match the XML file name for your received card
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_request_card, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = requests.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(requests[position])
    }
}