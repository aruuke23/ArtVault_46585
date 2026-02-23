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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.artvault.R;
import com.example.artvault.model.Artist;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

// ДОБАВЬТЕ ЭТОТ ИМПОРТ
import com.example.artvault.ui.ArtistAdapter;

public class SearchArtistsFragment extends Fragment {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private ArtistAdapter adapter;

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

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        viewModel.getSearchArtists().observe(getViewLifecycleOwner(), artists -> {
            updateUI(artists);
        });
    }

    private void updateUI(List<Artist> artists) {
        if (artists != null && !artists.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            // УБРАТЬ полный путь, оставить просто ArtistAdapter
            adapter = new ArtistAdapter(artists, artist -> {
                // Открыть детали художника
                Bundle bundle = new Bundle();
                bundle.putInt("artistId", artist.getId());
                getParentFragmentManager().setFragmentResult("openArtist", bundle);
            });

            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Художники не найдены");
        }
    }
}