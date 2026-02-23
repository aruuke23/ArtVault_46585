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
import com.example.artvault.database.FavoriteArtwork;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class FavoriteArtworkAdapter extends RecyclerView.Adapter<FavoriteArtworkAdapter.FavoriteArtworkViewHolder> {

    private List<FavoriteArtwork> favoriteArtworks;
    private OnFavoriteArtworkClickListener listener;
    private MainViewModel viewModel;

    public interface OnFavoriteArtworkClickListener {
        void onFavoriteArtworkClick(FavoriteArtwork favoriteArtwork);
    }

    public FavoriteArtworkAdapter(List<FavoriteArtwork> favoriteArtworks, OnFavoriteArtworkClickListener listener, MainViewModel viewModel) {
        this.favoriteArtworks = favoriteArtworks;
        this.listener = listener;
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public FavoriteArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_artwork, parent, false);
        return new FavoriteArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteArtworkViewHolder holder, int position) {
        FavoriteArtwork favoriteArtwork = favoriteArtworks.get(position);
        holder.bind(favoriteArtwork, listener, viewModel);
    }

    @Override
    public int getItemCount() {
        return favoriteArtworks.size();
    }

    static class FavoriteArtworkViewHolder extends RecyclerView.ViewHolder {
        private ImageView artworkImage;
        private TextView titleText;
        private TextView artistText;
        private TextView yearText;
        private ImageView favoriteIcon;
        private View itemView;

        public FavoriteArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            artworkImage = itemView.findViewById(R.id.artwork_image);
            titleText = itemView.findViewById(R.id.artwork_title);
            artistText = itemView.findViewById(R.id.artwork_artist);
            yearText = itemView.findViewById(R.id.artwork_year);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
        }

        public void bind(FavoriteArtwork favoriteArtwork, OnFavoriteArtworkClickListener listener, MainViewModel viewModel) {
            titleText.setText(favoriteArtwork.getTitle());
            artistText.setText(favoriteArtwork.getArtist());
            yearText.setText(String.valueOf(favoriteArtwork.getYear()));

            // Загружаем изображение
            if (favoriteArtwork.getImageUrl() != null && !favoriteArtwork.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(favoriteArtwork.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(artworkImage);
            }

            // Иконка всегда видна (в избранном она золотая)
            favoriteIcon.setVisibility(View.VISIBLE);
            favoriteIcon.setImageResource(R.drawable.ic_favorite_gold);

            // Клик по иконке избранного (удаление из избранного)
            favoriteIcon.setOnClickListener(v -> {
                if (viewModel != null) {
                    // Нужно найти оригинальную картину по ID
                    com.example.artvault.model.Artwork artwork = viewModel.getArtworkById(favoriteArtwork.getId());
                    if (artwork != null) {
                        viewModel.toggleArtworkFavorite(artwork);
                    }
                }
            });

            // Клик по всей карточке для перехода на детальный экран
            itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putInt("artworkId", favoriteArtwork.getId());

                Navigation.findNavController(v)
                        .navigate(R.id.artworkDetailFragment, bundle);
            });
        }
    }
}