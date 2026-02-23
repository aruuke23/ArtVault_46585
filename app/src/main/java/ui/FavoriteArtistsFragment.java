package com.example.artvault.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.artvault.R;
import com.example.artvault.database.FavoriteArtist;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class FavoriteArtistsFragment extends Fragment {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private com.example.artvault.ui.FavoriteArtistAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.results_recycler);
        emptyView = view.findViewById(R.id.empty_text);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        viewModel.getFavoriteArtists().observe(getViewLifecycleOwner(), favoriteArtists -> {
            if (favoriteArtists != null && !favoriteArtists.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);

                adapter = new com.example.artvault.ui.FavoriteArtistAdapter(favoriteArtists, favoriteArtist -> {
                    // Переход на детальный экран художника
                    Bundle bundle = new Bundle();
                    // Нужно найти ID художника по имени
                    bundle.putInt("artistId", 0); // Временно
                    Navigation.findNavController(view)
                            .navigate(R.id.artistDetailFragment, bundle);
                }, viewModel);

                recyclerView.setAdapter(adapter);
            } else {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                emptyView.setText("Нет избранных художников");
            }
        });
    }
}