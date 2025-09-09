package com.example.skillora

import android.util.Log

object SwapManager {
    private val swapList = mutableListOf<Course>()

    fun addCourse(course: Course) {
        if (!swapList.any { it.course_name == course.course_name && it.instructor_name == course.instructor_name }) {
            swapList.add(course)
            Log.d("SwapManager", "Added: ${course.course_name}. Total items: ${swapList.size}")
        } else {
            Log.d("SwapManager", "Course already in list: ${course.course_name}")
        }
    }

    fun removeCourse(course: Course) {
        swapList.removeAll { it.course_name == course.course_name && it.instructor_name == course.instructor_name }
        Log.d("SwapManager", "Removed: ${course.course_name}. Total items: ${swapList.size}")
    }

    fun getSwapList(): List<Course> {
        return swapList.toList()
    }
}