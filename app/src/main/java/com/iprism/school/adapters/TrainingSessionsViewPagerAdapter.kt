package com.iprism.school.adapters

import androidx.appcompat.app.AppCompatActivity
import com.iprism.school.fragments.CompletedTrainingSessionsFragment
import com.iprism.school.fragments.OngoingTrainingSessionsFragment

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class TrainingSessionsViewPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OngoingTrainingSessionsFragment()
            1 -> CompletedTrainingSessionsFragment()
            else -> OngoingTrainingSessionsFragment()
        }
    }
}
