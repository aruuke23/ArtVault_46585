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
import com.example.artvault.model.Artwork;
import com.example.artvault.model.Museum;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class MuseumDetailFragment extends Fragment {

    private static final String ARG_MUSEUM_ID = "museumId";

    private MainViewModel viewModel;
    private ImageView museumImage;
    private ImageView backButton;
    private ImageView favoriteButton;
    private TextView museumName;
    private TextView museumEmoji;
    private TextView museumLocation;
    private TextView museumFounded;
    private TextView museumArtworks;
    private TextView museumVisitors;
    private TextView museumDescription;
    private RecyclerView artworksRecycler;

    private int museumId;
    private Museum currentMuseum;
    private com.example.artvault.ui.ArtworkAdapter artworkAdapter;  // ИСПРАВЛЕНО: убран полный путь

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            museumId = getArguments().getInt(ARG_MUSEUM_ID, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_museum_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        if (museumId > 0) {
            loadMuseum();
        }

        setupClickListeners(view);
    }

    private void initViews(View view) {
        museumImage = view.findViewById(R.id.museum_image);
        backButton = view.findViewById(R.id.back_button);
        favoriteButton = view.findViewById(R.id.favorite_button);
        museumName = view.findViewById(R.id.museum_name);
        museumEmoji = view.findViewById(R.id.museum_emoji);
        museumLocation = view.findViewById(R.id.museum_location);
        museumFounded = view.findViewById(R.id.museum_founded);
        museumArtworks = view.findViewById(R.id.museum_artworks);
        museumVisitors = view.findViewById(R.id.museum_visitors);
        museumDescription = view.findViewById(R.id.museum_description);
        artworksRecycler = view.findViewById(R.id.museum_artworks_recycler);

        artworksRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadMuseum() {
        currentMuseum = viewModel.getMuseumById(museumId);
        if (currentMuseum != null) {
            displayMuseum(currentMuseum);
            loadMuseumArtworks();
        }
    }

    private void displayMuseum(Museum museum) {
        museumName.setText(museum.getName());
        museumEmoji.setText(museum.getEmoji());
        museumLocation.setText(museum.getCity() + ", " + museum.getCountry());
        museumFounded.setText(String.valueOf(museum.getFoundedYear()));
        museumDescription.setText(museum.getDescription());

        // Форматируем количество произведений
        String artworksCount;
        if (museum.getArtworksCount() >= 1000000) {
            artworksCount = (museum.getArtworksCount() / 1000000) + " млн";
        } else if (museum.getArtworksCount() >= 1000) {
            artworksCount = (museum.getArtworksCount() / 1000) + " тыс";
        } else {
            artworksCount = String.valueOf(museum.getArtworksCount());
        }
        museumArtworks.setText(artworksCount);

        // Форматируем количество посетителей
        String visitorsCount;
        if (museum.getVisitorsYear() >= 1000000) {
            visitorsCount = (museum.getVisitorsYear() / 1000000) + " млн";
        } else if (museum.getVisitorsYear() >= 1000) {
            visitorsCount = (museum.getVisitorsYear() / 1000) + " тыс";
        } else {
            visitorsCount = String.valueOf(museum.getVisitorsYear());
        }
        museumVisitors.setText(visitorsCount);

        // Загружаем изображение
        if (museum.getMuseumImageUrl() != null && !museum.getMuseumImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(museum.getMuseumImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(museumImage);
        }

        updateFavoriteButton(museum.isFavorite());
    }

    private void loadMuseumArtworks() {
        List<Artwork> artworks = viewModel.getArtworksByMuseum(museumId);

        // ИСПРАВЛЕНО: передаем viewModel в адаптер
        artworkAdapter = new com.example.artvault.ui.ArtworkAdapter(artworks, artwork -> {
            // Переход к деталям картины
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
            if (currentMuseum != null) {
                viewModel.toggleMuseumFavorite(currentMuseum);
                updateFavoriteButton(currentMuseum.isFavorite());
                Toast.makeText(getContext(),
                        currentMuseum.isFavorite() ? "Добавлено в избранное" : "Удалено из избранного",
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