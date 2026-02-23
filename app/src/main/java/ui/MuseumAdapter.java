package com.example.artvault.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artvault.R;
import com.example.artvault.model.Museum;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class MuseumAdapter extends RecyclerView.Adapter<MuseumAdapter.MuseumViewHolder> {

    private List<Museum> museums;
    private OnMuseumClickListener listener;
    private MainViewModel viewModel;

    public interface OnMuseumClickListener {
        void onMuseumClick(Museum museum);
    }

    public MuseumAdapter(List<Museum> museums, OnMuseumClickListener listener, MainViewModel viewModel) {
        this.museums = museums;
        this.listener = listener;
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public MuseumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_museum, parent, false);
        return new MuseumViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MuseumViewHolder holder, int position) {
        Museum museum = museums.get(position);
        holder.bind(museum, listener, viewModel);
    }

    @Override
    public int getItemCount() {
        return museums.size();
    }

    static class MuseumViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageArtwork;
        private TextView textEmoji;
        private TextView textName;
        private TextView textCity;
        private TextView textArtworks;
        private TextView textFounded;
        private ImageView favoriteButton;
        private View goldBorder;

        public MuseumViewHolder(@NonNull View itemView) {
            super(itemView);
            imageArtwork = itemView.findViewById(R.id.image_museum_artwork);
            textEmoji = itemView.findViewById(R.id.text_museum_emoji);
            textName = itemView.findViewById(R.id.text_museum_name);
            textCity = itemView.findViewById(R.id.text_museum_city);
            textArtworks = itemView.findViewById(R.id.text_museum_artworks);
            textFounded = itemView.findViewById(R.id.text_museum_founded);
            favoriteButton = itemView.findViewById(R.id.favorite_button);
            goldBorder = itemView.findViewById(R.id.gold_border);
        }

        public void bind(Museum museum, OnMuseumClickListener listener, MainViewModel viewModel) {
            textName.setText(museum.getName());
            textCity.setText(museum.getCity() + ", " + museum.getCountry());
            textFounded.setText("Основан в " + museum.getFoundedYear());

            // Форматируем число произведений
            String artworksCount;
            if (museum.getArtworksCount() >= 1000000) {
                artworksCount = (museum.getArtworksCount() / 1000000) + " млн";
            } else if (museum.getArtworksCount() >= 1000) {
                artworksCount = (museum.getArtworksCount() / 1000) + " тыс";
            } else {
                artworksCount = String.valueOf(museum.getArtworksCount());
            }
            textArtworks.setText(artworksCount + " произведений");

            // Загружаем изображение музея
            if (museum.getMuseumImageUrl() != null && !museum.getMuseumImageUrl().isEmpty()) {
                imageArtwork.setVisibility(View.VISIBLE);
                textEmoji.setVisibility(View.GONE);

                Glide.with(itemView.getContext())
                        .load(museum.getMuseumImageUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(imageArtwork);
            } else {
                imageArtwork.setVisibility(View.GONE);
                textEmoji.setVisibility(View.VISIBLE);
                textEmoji.setText(museum.getEmoji());
            }

            // Обновляем иконку избранного
            updateFavoriteIcon(museum.isFavorite());

            // Клик по иконке избранного
            favoriteButton.setOnClickListener(v -> {
                if (viewModel != null) {
                    viewModel.toggleMuseumFavorite(museum);
                    updateFavoriteIcon(museum.isFavorite());
                }
            });

            // Золотая рамка для избранного
            if (museum.isFavorite()) {
                goldBorder.setVisibility(View.VISIBLE);
            } else {
                goldBorder.setVisibility(View.GONE);
            }

            // Клик по всей карточке
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMuseumClick(museum);
                }
            });
        }

        private void updateFavoriteIcon(boolean isFavorite) {
            if (isFavorite) {
                favoriteButton.setImageResource(R.drawable.ic_favorite_gold);
                favoriteButton.setAlpha(1.0f);
            } else {
                favoriteButton.setImageResource(R.drawable.ic_favorite_border);
                favoriteButton.setAlpha(0.5f);
            }
        }
    }
}