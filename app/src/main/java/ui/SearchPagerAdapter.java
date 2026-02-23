package com.example.artvault.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class SearchPagerAdapter extends FragmentStateAdapter {

    public SearchPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new com.example.artvault.ui.SearchArtworksFragment();
            case 1:
                return new com.example.artvault.ui.SearchMuseumsFragment();
            case 2:
                return new com.example.artvault.ui.SearchArtistsFragment();
            default:
                return new com.example.artvault.ui.SearchArtworksFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}