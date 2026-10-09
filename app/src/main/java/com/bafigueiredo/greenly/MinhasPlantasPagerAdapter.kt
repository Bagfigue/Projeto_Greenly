package com.bafigueiredo.greenly

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MinhasPlantasPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(position: Int): Fragment {

        return when (position) {

            0 -> MinhasPlantasFragment()

            1 -> LocaisFragment()

            else -> throw IllegalArgumentException(
                "Página inválida"
            )
        }
    }
}