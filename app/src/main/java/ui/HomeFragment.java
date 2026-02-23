package com.example.artvault.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation; // ДОБАВЛЕНО для навигации
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.artvault.R;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class HomeFragment extends Fragment {

    private MainViewModel viewModel;

    private ImageView imageArtwork;
    private TextView textEmoji;
    private TextView textTitle;
    private TextView textArtistYear;
    private TextView textStyle;
    private TextView textTechnique;
    private TextView textDescription;
    private TextView textMuseumInfo;
    private Button buttonFavorite;
    private RecyclerView recyclerMuseums;
    private com.example.artvault.ui.MuseumAdapter museumAdapter; // ИСПРАВЛЕНО: убран полный путь

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false);
        recyclerMuseums.setLayoutManager(layoutManager);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        setupObservers();
        setupClickListeners();
    }

    private void initViews(View view) {
        imageArtwork = view.findViewById(R.id.image_artwork);
        textEmoji = view.findViewById(R.id.text_emoji);
        textTitle = view.findViewById(R.id.text_title);
        textArtistYear = view.findViewById(R.id.text_artist_year);
        textStyle = view.findViewById(R.id.text_style);
        textTechnique = view.findViewById(R.id.text_technique);
        textDescription = view.findViewById(R.id.text_description);
        textMuseumInfo = view.findViewById(R.id.text_museum_info);
        buttonFavorite = view.findViewById(R.id.button_favorite);
        recyclerMuseums = view.findViewById(R.id.recycler_museums);
    }

    private void setupObservers() {
        viewModel.getDailyArtwork().observe(getViewLifecycleOwner(), artwork -> {
            if (artwork != null) {
                displayArtwork(artwork);

                Museum museum = viewModel.getMuseumById(artwork.getMuseumId());
                if (museum != null) {
                    displayMuseum(museum);
                }
            }
        });

        viewModel.getMuseums().observe(getViewLifecycleOwner(), museums -> {
            if (museums != null && !museums.isEmpty()) {
                setupMuseumsRecycler(museums);
            }
        });
    }

    private void setupMuseumsRecycler(List<Museum> museums) {
        List<Museum> topMuseums = museums.size() > 10 ? museums.subList(0, 10) : museums;

        // ИСПРАВЛЕНО: передаем viewModel в адаптер
        museumAdapter = new com.example.artvault.ui.MuseumAdapter(topMuseums, museum -> {
            // ИСПРАВЛЕНО: переход к детальному фрагменту музея
            Bundle bundle = new Bundle();
            bundle.putInt("museumId", museum.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.museumDetailFragment, bundle);
        }, viewModel);

        recyclerMuseums.setAdapter(museumAdapter);
    }

    private void setupClickListeners() {
        buttonFavorite.setOnClickListener(v -> {
            Artwork current = viewModel.getDailyArtwork().getValue();
            if (current != null) {
                viewModel.toggleArtworkFavorite(current);
                updateFavoriteButton(current.isFavorite());

                String message = current.isFavorite() ?
                        "Добавлено в избранное" : "Удалено из избранного";
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayArtwork(Artwork artwork) {
        textEmoji.setText(artwork.getEmoji());
        textTitle.setText(artwork.getTitle());

        String artistYear = artwork.getArtist() + ", " + artwork.getYear();
        textArtistYear.setText(artistYear);

        textStyle.setText(artwork.getStyle());

        String technique = artwork.getTechnique() + " • " + artwork.getDimensions();
        textTechnique.setText(technique);

        String shortDesc = shortenDescription(artwork.getDescription());
        textDescription.setText(shortDesc);

        updateFavoriteButton(artwork.isFavorite());

        if (artwork.getImageUrl() != null && !artwork.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(artwork.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .into(imageArtwork);
        } else {
            imageArtwork.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    private void displayMuseum(Museum museum) {
        String museumText = "🏛️ " + museum.getName() + ", " + museum.getCity() +
                ", " + museum.getCountry();

        if (museum.getFoundedYear() > 0) {
            museumText += "\nОснован в " + museum.getFoundedYear() + " году";
        }

        textMuseumInfo.setText(museumText);
    }

    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            buttonFavorite.setText("❤️");
            buttonFavorite.setAlpha(1.0f);
        } else {
            buttonFavorite.setText("🤍");
            buttonFavorite.setAlpha(0.5f);
        }
    }

    private String shortenDescription(String description) {
        if (description == null || description.isEmpty()) {
            return "Описание отсутствует";
        }

        if (description.length() <= 120) {
            return description;
        }

        String shortened = description.substring(0, 117);
        int lastSpace = shortened.lastIndexOf(' ');

        if (lastSpace > 50) {
            shortened = shortened.substring(0, lastSpace);
        }

        return shortened + "...";
    }
}