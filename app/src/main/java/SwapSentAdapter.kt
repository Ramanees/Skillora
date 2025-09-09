package com.example.skillora

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView

class SwapSentAdapter(
    private val sentRequests: List<SentRequest>,
    private val onCardClicked: (SentRequest) -> Unit,
    private val onCancelClicked: (SentRequest) -> Unit
) : RecyclerView.Adapter<SwapSentAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgAvatar: ShapeableImageView = itemView.findViewById(R.id.imgAvatar)
        private val tvCourseName: TextView = itemView.findViewById(R.id.tvCourseName)
        private val tvReceiverName: TextView = itemView.findViewById(R.id.tvInstructorName) // Using the same TextView ID
        private val btnCancel: Button = itemView.findViewById(R.id.btnUnswap) // Using the same Button ID

        fun bind(request: SentRequest) {
            tvCourseName.text = request.course_name
            // Display the name of the person you sent the request TO
            tvReceiverName.text = "Sent to: ${request.receiver_name}"
            Glide.with(itemView.context).load(request.avatar_url).into(imgAvatar)

            itemView.setOnClickListener { onCardClicked(request) }
            btnCancel.setOnClickListener { onCancelClicked(request) }

            // Change the button text and behavior based on the request's status
            btnCancel.text = request.status?.uppercase()
            if (request.status.equals("pending", ignoreCase = true)) {
                btnCancel.isEnabled = true
                btnCancel.text = "CANCEL"
                btnCancel.setOnClickListener { onCancelClicked(request) }
            } else {
                // If the request is already accepted or declined, disable the button
                btnCancel.isEnabled = false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // This uses your existing layout for an unswap/cancel card
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_unswap_card, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = sentRequests.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(sentRequests[position])
    }
}