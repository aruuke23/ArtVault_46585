package com.example.artvault.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artvault.R;
import com.example.artvault.model.Artist;
import com.example.artvault.model.Artwork;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class ArtistDetailFragment extends Fragment {

    private static final String ARG_ARTIST_ID = "artistId";

    private MainViewModel viewModel;
    private ImageView artistImage;
    private ImageView backButton;
    private ImageView favoriteButton;
    private TextView artistName;
    private TextView artistYears;
    private TextView artistNationality;
    private TextView artistDescription;
    private RecyclerView artworksRecycler;

    private int artistId;
    private Artist currentArtist;
    private com.example.artvault.ui.ArtworkAdapter artworkAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            artistId = getArguments().getInt(ARG_ARTIST_ID, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_artist_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        if (artistId > 0) {
            loadArtist();
        }

        setupClickListeners(view);
    }

    private void initViews(View view) {
        artistImage = view.findViewById(R.id.artist_image);
        backButton = view.findViewById(R.id.back_button);
        favoriteButton = view.findViewById(R.id.favorite_button);
        artistName = view.findViewById(R.id.artist_name);
        artistYears = view.findViewById(R.id.artist_years);
        artistNationality = view.findViewById(R.id.artist_nationality);
        artistDescription = view.findViewById(R.id.artist_description);
        artworksRecycler = view.findViewById(R.id.artist_artworks_recycler);

        artworksRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadArtist() {
        currentArtist = viewModel.getArtistById(artistId);
        if (currentArtist != null) {
            displayArtist(currentArtist);
            loadArtistArtworks();
        }
    }

    private void displayArtist(Artist artist) {
        artistName.setText(artist.getName());
        artistYears.setText(artist.getBirthYear() + " - " + artist.getDeathYear());
        artistNationality.setText(artist.getNationality());
        artistDescription.setText(artist.getDescription());

        if (artist.getPortraitUrl() != null && !artist.getPortraitUrl().isEmpty()) {
            Glide.with(this)
                    .load(artist.getPortraitUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(artistImage);
        }

        updateFavoriteButton(artist.isFavorite());
    }

    private void loadArtistArtworks() {
        List<Artwork> artworks = viewModel.getArtworksByArtist(currentArtist.getName());

        artworkAdapter = new com.example.artvault.ui.ArtworkAdapter(artworks, artwork -> {
            Bundle bundle = new Bundle();
            bundle.putInt("artworkId", artwork.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.artworkDetailFragment, bundle);
        }, viewModel);

        artworksRecycler.setAdapter(artworkAdapter);
    }

    private void setupClickListeners(View view) {
        backButton.setOnClickListener(v -> {
            Navigation.findNavController(v).popBackStack();
        });

        favoriteButton.setOnClickListener(v -> {
            if (currentArtist != null) {
                viewModel.toggleArtistFavorite(currentArtist);
                updateFavoriteButton(currentArtist.isFavorite());
                Toast.makeText(getContext(),
                        currentArtist.isFavorite() ? "Добавлено в избранное" : "Удалено из избранного",
                        Toast.LENGTH_SHORT).show();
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