package com.example.artvault.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.artvault.R;
import com.example.artvault.viewmodel.MainViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class SearchFragment extends Fragment {

    private MainViewModel viewModel;
    private EditText searchInput;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private com.example.artvault.ui.SearchPagerAdapter pagerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        setupSearch();
        setupViewPager();
    }

    private void initViews(View view) {
        searchInput = view.findViewById(R.id.search_input);
        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.view_pager);
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Не используется
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (viewModel != null) {
                    viewModel.search(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Не используется
            }
        });
    }

    private void setupViewPager() {
        // ИСПРАВЛЕНО: используем requireActivity() вместо this
        pagerAdapter = new com.example.artvault.ui.SearchPagerAdapter(requireActivity());
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case 0:
                        tab.setText("Картины");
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
        if (getResources() != null) {
            tabLayout.setSelectedTabIndicatorColor(getResources().getColor(R.color.gold));
            tabLayout.setTabTextColors(
                    getResources().getColor(R.color.gray),
                    getResources().getColor(R.color.gold)
            );
        }
    }
}