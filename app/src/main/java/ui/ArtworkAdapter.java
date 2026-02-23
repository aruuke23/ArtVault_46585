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
import com.example.artvault.model.Artwork;

import java.util.List;

public class ArtworkAdapter extends RecyclerView.Adapter<ArtworkAdapter.ArtworkViewHolder> {

    private List<Artwork> artworks;
    private OnArtworkClickListener listener;

    public interface OnArtworkClickListener {
        void onArtworkClick(Artwork artwork);
    }

    public ArtworkAdapter(List<Artwork> artworks, OnArtworkClickListener listener) {
        this.artworks = artworks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artwork, parent, false);
        return new ArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtworkViewHolder holder, int position) {
        Artwork artwork = artworks.get(position);
        holder.bind(artwork, listener);
    }

    @Override
    public int getItemCount() {
        return artworks.size();
    }

    static class ArtworkViewHolder extends RecyclerView.ViewHolder {
        private ImageView artworkImage;
        private TextView titleText;
        private TextView artistText;
        private TextView yearText;
        private ImageView favoriteIcon;

        public ArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            artworkImage = itemView.findViewById(R.id.artwork_image);
            titleText = itemView.findViewById(R.id.artwork_title);
            artistText = itemView.findViewById(R.id.artwork_artist);
            yearText = itemView.findViewById(R.id.artwork_year);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
        }

        public void bind(Artwork artwork, OnArtworkClickListener listener) {
            titleText.setText(artwork.getTitle());
            artistText.setText(artwork.getArtist());
            yearText.setText(String.valueOf(artwork.getYear()));

            // Загружаем изображение
            if (artwork.getImageUrl() != null && !artwork.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(artwork.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(artworkImage);
            }

            // Иконка избранного
            if (artwork.isFavorite()) {
                favoriteIcon.setVisibility(View.VISIBLE);
            } else {
                favoriteIcon.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onArtworkClick(artwork);
                }
            });
        }
    }
}