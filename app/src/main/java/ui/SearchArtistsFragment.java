package com.example.artvault.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager; // ИЗМЕНЕНО: вместо GridLayoutManager
import androidx.recyclerview.widget.RecyclerView;

import com.example.artvault.R;
import com.example.artvault.model.Artist;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class SearchArtistsFragment extends Fragment {

    private static final String TAG = "SearchArtistsFragment";
    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private com.example.artvault.ui.ArtistAdapter adapter; // ИСПРАВЛЕНО: убран полный путь
    private List<Artist> allArtists;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.results_recycler);
        emptyView = view.findViewById(R.id.empty_text);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        // ИЗМЕНЕНО: LinearLayoutManager для одной колонки
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Получаем ВСЕХ художников
        viewModel.getArtists().observe(getViewLifecycleOwner(), artists -> {
            if (artists != null) {
                allArtists = artists;
                Log.d(TAG, "Загружено ВСЕХ художников: " + artists.size());
                displayArtists(artists, view);
            }
        });

        // Слушаем результаты поиска
        viewModel.getSearchArtists().observe(getViewLifecycleOwner(), searchedArtists -> {
            if (searchedArtists != null && !searchedArtists.isEmpty()) {
                Log.d(TAG, "Результаты поиска художников: " + searchedArtists.size());
                displayArtists(searchedArtists, view);
            } else if (searchedArtists != null && searchedArtists.isEmpty()) {
                if (allArtists != null) {
                    Log.d(TAG, "Поиск пуст, показываем всех художников");
                    displayArtists(allArtists, view);
                }
            }
        });
    }

    private void displayArtists(List<Artist> artists, View view) {
        if (artists != null && !artists.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            // ИСПРАВЛЕНО: передаем viewModel в адаптер
            adapter = new com.example.artvault.ui.ArtistAdapter(artists, artist -> {
                Bundle bundle = new Bundle();
                bundle.putInt("artistId", artist.getId());
                Navigation.findNavController(view)
                        .navigate(R.id.artistDetailFragment, bundle);
            }, viewModel);

            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Художники не найдены");
        }
    }
}