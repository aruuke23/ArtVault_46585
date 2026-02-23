package com.example.artvault.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artvault.R;
import com.example.artvault.database.FavoriteArtist;
import com.example.artvault.model.Artist;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class FavoriteArtistAdapter extends RecyclerView.Adapter<FavoriteArtistAdapter.FavoriteArtistViewHolder> {

    private List<FavoriteArtist> favoriteArtists;
    private OnFavoriteArtistClickListener listener;
    private MainViewModel viewModel;

    public interface OnFavoriteArtistClickListener {
        void onFavoriteArtistClick(FavoriteArtist favoriteArtist);
    }

    public FavoriteArtistAdapter(List<FavoriteArtist> favoriteArtists, OnFavoriteArtistClickListener listener, MainViewModel viewModel) {
        this.favoriteArtists = favoriteArtists;
        this.listener = listener;
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public FavoriteArtistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_artist, parent, false);
        return new FavoriteArtistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteArtistViewHolder holder, int position) {
        FavoriteArtist favoriteArtist = favoriteArtists.get(position);
        holder.bind(favoriteArtist, listener, viewModel);
    }

    @Override
    public int getItemCount() {
        return favoriteArtists.size();
    }

    static class FavoriteArtistViewHolder extends RecyclerView.ViewHolder {
        private ImageView portraitImage;
        private TextView nameText;
        private TextView yearsText;
        private TextView nationalityText;
        private ImageView favoriteIcon;
        private View itemView;

        public FavoriteArtistViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            portraitImage = itemView.findViewById(R.id.artist_portrait);
            nameText = itemView.findViewById(R.id.artist_name);
            yearsText = itemView.findViewById(R.id.artist_years);
            nationalityText = itemView.findViewById(R.id.artist_nationality);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
        }

        public void bind(FavoriteArtist favoriteArtist, OnFavoriteArtistClickListener listener, MainViewModel viewModel) {
            nameText.setText(favoriteArtist.getName());
            yearsText.setText(favoriteArtist.getBirthYear() + " - " + favoriteArtist.getDeathYear());
            nationalityText.setText(favoriteArtist.getNationality());

            // Загружаем портрет
            if (favoriteArtist.getPortraitUrl() != null && !favoriteArtist.getPortraitUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(favoriteArtist.getPortraitUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(portraitImage);
            }

            // Иконка всегда видна (в избранном она золотая)
            favoriteIcon.setVisibility(View.VISIBLE);
            favoriteIcon.setImageResource(R.drawable.ic_favorite_gold);

            // Клик по иконке избранного (удаление из избранного)
            favoriteIcon.setOnClickListener(v -> {
                if (viewModel != null) {
                    // Нужно найти оригинального художника по имени
                    Artist artist = viewModel.getArtistByName(favoriteArtist.getName());
                    if (artist != null) {
                        viewModel.toggleArtistFavorite(artist);
                    }
                }
            });

            // Клик по всей карточке для перехода на детальный экран
            itemView.setOnClickListener(v -> {
                // Создаем Bundle с ID художника (нужно найти по имени)
                Artist artist = viewModel.getArtistByName(favoriteArtist.getName());
                if (artist != null) {
                    Bundle bundle = new Bundle();
                    bundle.putInt("artistId", artist.getId());

                    Navigation.findNavController(v)
                            .navigate(R.id.artistDetailFragment, bundle);
                }
            });
        }
    }
}