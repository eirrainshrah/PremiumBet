package com.sports.premium.bet.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.sports.premium.bet.fragment.StandingsFragment
import com.sports.premium.bet.fragment.TeamListFragment

class LeaguePagerAdapter(
    fragment: Fragment,
    private val sportIndex: Int
) : FragmentStateAdapter(fragment) {

    override fun getItemCount() = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> StandingsFragment.newInstance(sportIndex)
            1 -> TeamListFragment.newInstance(sportIndex)
            else -> StandingsFragment.newInstance(sportIndex)
        }
    }
}
