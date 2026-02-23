package com.example.artvault.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.artvault.R;
import com.example.artvault.viewmodel.MainViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class FavoritesFragment extends Fragment {

    private MainViewModel viewModel;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private com.example.artvault.ui.FavoritesPagerAdapter pagerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.view_pager);

        setupViewPager();
    }

    private void setupViewPager() {
        // ИСПРАВЛЕНО: используем requireActivity() вместо this
        pagerAdapter = new com.example.artvault.ui.FavoritesPagerAdapter(requireActivity());
        viewPager.setAdapter(pagerAdapter);

        // ИСПРАВЛЕНО: правильный синтаксис для TabLayoutMediator
        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case 0:
                        tab.setText("Картины");  // ИСПРАВЛЕНО: "Картины" вместо "Катушка"
                        break;
                    case 1:
                        tab.setText("Музеи");
                        break;
                    case 2:
                        tab.setText("Художники");
                        break;
                }
            }
        }).attach();

        // Устанавливаем цвета табов
        tabLayout.setSelectedTabIndicatorColor(getResources().getColor(R.color.gold));
        tabLayout.setTabTextColors(
                getResources().getColor(R.color.gray),
                getResources().getColor(R.color.gold)
        );
    }
}