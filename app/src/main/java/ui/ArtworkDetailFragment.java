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

import com.bumptech.glide.Glide;
import com.example.artvault.R;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.viewmodel.MainViewModel;

public class ArtworkDetailFragment extends Fragment {

    private static final String ARG_ARTWORK_ID = "artworkId";

    private MainViewModel viewModel;
    private ImageView artworkImage;
    private ImageView backButton;
    private ImageView favoriteButton;
    private TextView artworkTitle;
    private TextView artworkArtist;
    private TextView artworkYear;
    private TextView artworkStyle;
    private TextView artworkMuseum;
    private TextView artworkTechnique;
    private TextView artworkDimensions;
    private TextView artworkDescription;
    private Button viewMuseumButton;

    private int artworkId;
    private Artwork currentArtwork;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            artworkId = getArguments().getInt(ARG_ARTWORK_ID, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_artwork_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        if (artworkId > 0) {
            loadArtwork();
        }

        setupClickListeners();
    }

    private void initViews(View view) {
        artworkImage = view.findViewById(R.id.artwork_image);
        backButton = view.findViewById(R.id.back_button);
        favoriteButton = view.findViewById(R.id.favorite_button);
        artworkTitle = view.findViewById(R.id.artwork_title);
        artworkArtist = view.findViewById(R.id.artwork_artist);
        artworkYear = view.findViewById(R.id.artwork_year);
        artworkStyle = view.findViewById(R.id.artwork_style);
        artworkMuseum = view.findViewById(R.id.artwork_museum);
        artworkTechnique = view.findViewById(R.id.artwork_technique);
        artworkDimensions = view.findViewById(R.id.artwork_dimensions);
        artworkDescription = view.findViewById(R.id.artwork_description);
        viewMuseumButton = view.findViewById(R.id.view_museum_button);
    }

    private void loadArtwork() {
        currentArtwork = viewModel.getArtworkById(artworkId);
        if (currentArtwork != null) {
            displayArtwork(currentArtwork);
        }
    }

    private void displayArtwork(Artwork artwork) {
        artworkTitle.setText(artwork.getTitle());
        artworkArtist.setText(artwork.getArtist());
        artworkYear.setText(String.valueOf(artwork.getYear()));
        artworkStyle.setText(artwork.getStyle());
        artworkTechnique.setText(artwork.getTechnique());
        artworkDimensions.setText(artwork.getDimensions());
        artworkDescription.setText(artwork.getDescription());

        // Загружаем музей
        Museum museum = viewModel.getMuseumById(artwork.getMuseumId());
        if (museum != null) {
            artworkMuseum.setText(museum.getName());
        }

        // Загружаем изображение
        if (artwork.getImageUrl() != null && !artwork.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(artwork.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(artworkImage);
        }

        updateFavoriteButton(artwork.isFavorite());
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
        });

        favoriteButton.setOnClickListener(v -> {
            if (currentArtwork != null) {
                viewModel.toggleArtworkFavorite(currentArtwork);
                updateFavoriteButton(currentArtwork.isFavorite());
                Toast.makeText(getContext(),
                        currentArtwork.isFavorite() ? "Добавлено в избранное" : "Удалено из избранного",
                        Toast.LENGTH_SHORT).show();
            }
        });

        viewMuseumButton.setOnClickListener(v -> {
            if (currentArtwork != null) {
                Bundle bundle = new Bundle();
                bundle.putInt("museumId", currentArtwork.getMuseumId());

                com.example.artvault.ui.MuseumDetailFragment fragment = new com.example.artvault.ui.MuseumDetailFragment();
                fragment.setArguments(bundle);

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.nav_host_fragment, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_favorite_gold);
            favoriteButton.setAlpha(1.0f);
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite_border);
            favoriteButton.setAlpha(0.5f);
        }
    }
}