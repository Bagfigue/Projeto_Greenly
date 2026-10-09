package com.bafigueiredo.greenly

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class DetalhesPlantaPagerAdapter(
    activity: FragmentActivity,
    private val plantaId: String
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(
        position: Int
    ): Fragment {

        return when (position) {

            0 ->
                VisaoGeralFragment.newInstance(
                    plantaId
                )

            1 ->
                SobrePlantaFragment.newInstance(
                    plantaId
                )

            else ->
                throw IllegalArgumentException(
                    "Posição inválida"
                )
        }
    }
}