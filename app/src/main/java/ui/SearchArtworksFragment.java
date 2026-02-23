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
import com.example.artvault.model.Artwork;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

// ИМПОРТ АДАПТЕРА
import com.example.artvault.ui.ArtworkAdapter;

public class SearchArtworksFragment extends Fragment {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private ArtworkAdapter adapter;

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

        viewModel.getSearchArtworks().observe(getViewLifecycleOwner(), artworks -> {
            updateUI(artworks);
        });
    }

    private void updateUI(List<Artwork> artworks) {
        if (artworks != null && !artworks.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            adapter = new ArtworkAdapter(artworks, artwork -> {
                Bundle bundle = new Bundle();
                bundle.putInt("artworkId", artwork.getId());
                getParentFragmentManager().setFragmentResult("openArtwork", bundle);
            });

            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Картины не найдены");
        }
    }
}