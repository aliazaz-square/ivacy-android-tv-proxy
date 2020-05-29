package com.ivacy.ui.main;

/**
 * Created by asad on 8/24/17.
 */


import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.purposes.PurposesFragment;
import com.ivacy.ui.main.quickConnect.QuickConnectFragment;

public class PagerAdapter extends FragmentStatePagerAdapter {
    int mNumOfTabs;

    public PagerAdapter(FragmentManager fm, int NumOfTabs) {
        super(fm);
        this.mNumOfTabs = NumOfTabs;
    }

    @Override
    public Fragment getItem(int position) {

        switch (position) {
            case 0:
                PurposesFragment purposesFragment = new PurposesFragment();
                return purposesFragment;
            case 1:
                QuickConnectFragment quickConnectFragment = new QuickConnectFragment();
                return quickConnectFragment;
            case 2:
                LocationsFragment locationsFragment = new LocationsFragment();
                return locationsFragment;
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
