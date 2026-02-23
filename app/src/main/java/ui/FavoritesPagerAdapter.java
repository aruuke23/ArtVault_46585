package com.example.artvault.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class FavoritesPagerAdapter extends FragmentStateAdapter {

    public FavoritesPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new FavoriteArtworksFragment();
            case 1:
                return new FavoriteMuseumsFragment();
            case 2:
                return new FavoriteArtistsFragment();
            default:
                return new FavoriteArtworksFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}