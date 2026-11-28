package com.mpruy.project_uas_nmp.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mpruy.spotnugas.AddSpotFragment
import com.mpruy.spotnugas.ExploreFragment
import com.mpruy.spotnugas.FavoriteFragment

class MainViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    // 3 Halaman Fragment: 0 = Explore, 1 = AddSpot, 2 = Favorite
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ExploreFragment()
            1 -> AddSpotFragment()
            2 -> FavoriteFragment()
            else -> ExploreFragment()
        }
    }
}
