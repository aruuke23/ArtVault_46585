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
import com.example.artvault.model.Artwork;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class SearchArtworksFragment extends Fragment {

    private static final String TAG = "SearchArtworksFragment";
    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private com.example.artvault.ui.ArtworkAdapter adapter; // ИСПРАВЛЕНО: убран полный путь
    private List<Artwork> allArtworks;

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

        // ИЗМЕНЕНО: LinearLayoutManager для одной колонки вместо GridLayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Получаем ВСЕ картины
        viewModel.getArtworks().observe(getViewLifecycleOwner(), artworks -> {
            if (artworks != null) {
                allArtworks = artworks;
                Log.d(TAG, "Загружено ВСЕХ картин: " + artworks.size());
                displayArtworks(artworks, view);
            }
        });

        // Слушаем результаты поиска
        viewModel.getSearchArtworks().observe(getViewLifecycleOwner(), searchedArtworks -> {
            if (searchedArtworks != null && !searchedArtworks.isEmpty()) {
                Log.d(TAG, "Результаты поиска: " + searchedArtworks.size());
                displayArtworks(searchedArtworks, view);
            } else if (searchedArtworks != null && searchedArtworks.isEmpty()) {
                if (allArtworks != null) {
                    Log.d(TAG, "Поиск пуст, показываем все картины");
                    displayArtworks(allArtworks, view);
                }
            }
        });
    }

    private void displayArtworks(List<Artwork> artworks, View view) {
        if (artworks != null && !artworks.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            // ИСПРАВЛЕНО: передаем viewModel в адаптер
            adapter = new com.example.artvault.ui.ArtworkAdapter(artworks, artwork -> {
                Bundle bundle = new Bundle();
                bundle.putInt("artworkId", artwork.getId());
                Navigation.findNavController(view)
                        .navigate(R.id.artworkDetailFragment, bundle);
            }, viewModel);

            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Картины не найдены");
        }
    }
}