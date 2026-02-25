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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.artvault.R;
import com.example.artvault.model.Artwork;
import com.example.artvault.model.FactItem;
import com.example.artvault.model.Museum;
import com.example.artvault.repository.FactsRepository;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class HomeFragment extends Fragment {

    private MainViewModel viewModel;

    // Картина дня
    private ImageView imageArtwork;
    private TextView  textEmoji, textTitle, textArtistYear;
    private TextView  textStyle, textTechnique, textDescription, textMuseumInfo;
    private Button    buttonFavorite;

    // Секции
    private RecyclerView recyclerMuseums;
    private RecyclerView recyclerArtworks;
    private RecyclerView recyclerFacts;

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
        setupRecyclers();

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        setupObservers();
        setupClickListeners();
        setupFacts();
    }

    private void initViews(View view) {
        imageArtwork    = view.findViewById(R.id.image_artwork);
        textEmoji       = view.findViewById(R.id.text_emoji);
        textTitle       = view.findViewById(R.id.text_title);
        textArtistYear  = view.findViewById(R.id.text_artist_year);
        textStyle       = view.findViewById(R.id.text_style);
        textTechnique   = view.findViewById(R.id.text_technique);
        textDescription = view.findViewById(R.id.text_description);
        textMuseumInfo  = view.findViewById(R.id.text_museum_info);
        buttonFavorite  = view.findViewById(R.id.button_favorite);
        recyclerMuseums = view.findViewById(R.id.recycler_museums);
        recyclerArtworks= view.findViewById(R.id.recycler_artworks);
        recyclerFacts   = view.findViewById(R.id.recycler_facts);
    }

    private void setupRecyclers() {
        // Музеи — горизонтальный, пары по 2 строки
        recyclerMuseums.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        // Картины — горизонтальный, пары по 2 строки
        recyclerArtworks.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        // Факты — горизонтальный, одна строка
        recyclerFacts.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void setupObservers() {
        // Картина дня
        viewModel.getDailyArtwork().observe(getViewLifecycleOwner(), artwork -> {
            if (artwork != null) {
                displayArtwork(artwork);
                Museum museum = viewModel.getMuseumById(artwork.getMuseumId());
                if (museum != null) displayMuseum(museum);
            }
        });

        // Список музеев → адаптер с парами
        viewModel.getMuseums().observe(getViewLifecycleOwner(), museums -> {
            if (museums != null && !museums.isEmpty()) {
                setupMuseumsGrid(museums);
            }
        });

        // Список картин → адаптер с парами
        viewModel.getArtworks().observe(getViewLifecycleOwner(), artworks -> {
            if (artworks != null && !artworks.isEmpty()) {
                setupArtworksGrid(artworks);
            }
        });
    }

    // ─── Музеи: сетка 2 строки, скролл вправо ────────────────────────────
    private void setupMuseumsGrid(List<Museum> museums) {
        MuseumPairAdapter adapter = new MuseumPairAdapter(museums, museum -> {
            Bundle bundle = new Bundle();
            bundle.putInt("museumId", museum.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.museumDetailFragment, bundle);
        });
        recyclerMuseums.setAdapter(adapter);
    }

    // ─── Картины: сетка 2 строки, скролл вправо ──────────────────────────
    private void setupArtworksGrid(List<Artwork> artworks) {
        ArtworkPairAdapter adapter = new ArtworkPairAdapter(artworks, artwork -> {
            // Переход к детальной странице картины (если есть)
            Bundle bundle = new Bundle();
            bundle.putInt("artworkId", artwork.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.artworkDetailFragment, bundle);
        });
        recyclerArtworks.setAdapter(adapter);
    }

    // ─── Факты из assets/facts.json ──────────────────────────────────────
    private void setupFacts() {
        List<FactItem> facts = FactsRepository.loadFacts(requireContext());
        if (!facts.isEmpty()) {
            recyclerFacts.setAdapter(new FactsAdapter(facts));
        }
    }

    private void setupClickListeners() {
        buttonFavorite.setOnClickListener(v -> {
            Artwork current = viewModel.getDailyArtwork().getValue();
            if (current != null) {
                viewModel.toggleArtworkFavorite(current);
                updateFavoriteButton(current.isFavorite());
                String msg = current.isFavorite() ? "Добавлено в избранное" : "Удалено из избранного";
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayArtwork(Artwork artwork) {
        textEmoji.setText(artwork.getEmoji());
        textTitle.setText(artwork.getTitle());
        textArtistYear.setText(artwork.getArtist() + ", " + artwork.getYear());
        textStyle.setText(artwork.getStyle());
        textTechnique.setText(artwork.getTechnique() + " • " + artwork.getDimensions());
        textDescription.setText(shortenDescription(artwork.getDescription()));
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
        String museumText = "🏛️ " + museum.getName() + ", " + museum.getCity()
                + ", " + museum.getCountry();
        if (museum.getFoundedYear() > 0) {
            museumText += "\nОснован в " + museum.getFoundedYear() + " году";
        }
        textMuseumInfo.setText(museumText);
    }

    private void updateFavoriteButton(boolean isFavorite) {
        buttonFavorite.setText(isFavorite ? "❤️" : "🤍");
        buttonFavorite.setAlpha(isFavorite ? 1.0f : 0.5f);
    }

    private String shortenDescription(String description) {
        if (description == null || description.isEmpty()) return "Описание отсутствует";
        if (description.length() <= 120) return description;
        String shortened = description.substring(0, 117);
        int lastSpace = shortened.lastIndexOf(' ');
        if (lastSpace > 50) shortened = shortened.substring(0, lastSpace);
        return shortened + "...";
    }
}