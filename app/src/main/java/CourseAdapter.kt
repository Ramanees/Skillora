package com.example.skillora

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView

class CoursesAdapter(
    private val courses: List<Course>,
    private val onCourseClicked: (Course) -> Unit,
    private val onSwapClicked: (Course) -> Unit
) : RecyclerView.Adapter<CoursesAdapter.CourseViewHolder>() {

    // This class holds the views for a single list item card.
    inner class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgAvatar: ShapeableImageView = itemView.findViewById(R.id.imgAvatar)
        private val tvCourseName: TextView = itemView.findViewById(R.id.tvCourseName)
        private val tvDomainName: TextView = itemView.findViewById(R.id.tvDomainName)
        private val tvInstructorName: TextView = itemView.findViewById(R.id.tvInstructorName)
        private val tvLevelValue: TextView = itemView.findViewById(R.id.tvLevelValue)
        private val btnSwap: Button = itemView.findViewById(R.id.btnswap)

        // This function binds a course's data to the views.
        fun bind(course: Course) {
            tvCourseName.text = course.course_name
            tvDomainName.text = course.domain_name
            tvInstructorName.text = course.instructor_name
            tvLevelValue.text = "Level : ${course.level}"
            Glide.with(itemView.context).load(course.avatar_url).into(imgAvatar)

            // Set click listeners
            itemView.setOnClickListener { onCourseClicked(course) }
            btnSwap.setOnClickListener { onSwapClicked(course) }
        }
    }

    // Called when RecyclerView needs a new ViewHolder (a new card).
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_swap_card, parent, false)
        return CourseViewHolder(view)
    }

    // Returns the total number of items in the list.
    override fun getItemCount(): Int = courses.size

    // Called by RecyclerView to display the data at a specific position.
    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }
}