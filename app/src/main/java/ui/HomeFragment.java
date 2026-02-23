package com.example.artvault.ui;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.artvault.viewmodel.MainViewModel;

public class HomeFragment extends Fragment {

    private MainViewModel viewModel;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Пока возвращаем пустой View
        // Потом заменим на inflate(R.layout.fragment_home, container, false)
        return new View(getContext());
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity())
                .get(MainViewModel.class);
        // Данные доступны через viewModel.getMuseums() и т.д.
    }
}
