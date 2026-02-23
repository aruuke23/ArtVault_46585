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
import com.example.artvault.viewmodel.MainViewModel;

public class FavoriteMuseumsFragment extends Fragment {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private FavoriteMuseumAdapter adapter;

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

        viewModel.getFavoriteMuseums().observe(getViewLifecycleOwner(), favoriteMuseums -> {
            if (favoriteMuseums != null && !favoriteMuseums.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);

                adapter = new FavoriteMuseumAdapter(favoriteMuseums, favoriteMuseum -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("museumId", favoriteMuseum.getId());
                    Navigation.findNavController(view)
                            .navigate(R.id.museumDetailFragment, bundle);
                }, viewModel);

                recyclerView.setAdapter(adapter);
            } else {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                emptyView.setText("Нет избранных музеев");
            }
        });
    }
}