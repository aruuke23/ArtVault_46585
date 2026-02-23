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
import com.example.artvault.model.Museum;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class SearchMuseumsFragment extends Fragment {

    private static final String TAG = "SearchMuseumsFragment";
    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private com.example.artvault.ui.MuseumAdapter adapter; // ИСПРАВЛЕНО: убран полный путь
    private List<Museum> allMuseums;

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

        // Получаем ВСЕ музеи
        viewModel.getMuseums().observe(getViewLifecycleOwner(), museums -> {
            if (museums != null) {
                allMuseums = museums;
                Log.d(TAG, "Загружено ВСЕХ музеев: " + museums.size());
                displayMuseums(museums, view);
            }
        });

        // Слушаем результаты поиска
        viewModel.getSearchMuseums().observe(getViewLifecycleOwner(), searchedMuseums -> {
            if (searchedMuseums != null && !searchedMuseums.isEmpty()) {
                Log.d(TAG, "Результаты поиска музеев: " + searchedMuseums.size());
                displayMuseums(searchedMuseums, view);
            } else if (searchedMuseums != null && searchedMuseums.isEmpty()) {
                if (allMuseums != null) {
                    Log.d(TAG, "Поиск пуст, показываем все музеи");
                    displayMuseums(allMuseums, view);
                }
            }
        });
    }

    private void displayMuseums(List<Museum> museums, View view) {
        if (museums != null && !museums.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            // ИСПРАВЛЕНО: передаем viewModel в адаптер
            adapter = new com.example.artvault.ui.MuseumAdapter(museums, museum -> {
                Bundle bundle = new Bundle();
                bundle.putInt("museumId", museum.getId());
                Navigation.findNavController(view)
                        .navigate(R.id.museumDetailFragment, bundle);
            }, viewModel);

            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Музеи не найдены");
        }
    }
}