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
import com.example.artvault.model.Artist;

import java.util.List;

public class ArtistAdapter extends RecyclerView.Adapter<ArtistAdapter.ArtistViewHolder> {

    private List<Artist> artists;
    private OnArtistClickListener listener;

    public interface OnArtistClickListener {
        void onArtistClick(Artist artist);
    }

    public ArtistAdapter(List<Artist> artists, OnArtistClickListener listener) {
        this.artists = artists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArtistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artist, parent, false);
        return new ArtistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtistViewHolder holder, int position) {
        Artist artist = artists.get(position);
        holder.bind(artist, listener);
    }

    @Override
    public int getItemCount() {
        return artists.size();
    }

    static class ArtistViewHolder extends RecyclerView.ViewHolder {
        private ImageView portraitImage;
        private TextView nameText;
        private TextView yearsText;
        private TextView nationalityText;
        private ImageView favoriteIcon;

        public ArtistViewHolder(@NonNull View itemView) {
            super(itemView);
            portraitImage = itemView.findViewById(R.id.artist_portrait);
            nameText = itemView.findViewById(R.id.artist_name);
            yearsText = itemView.findViewById(R.id.artist_years);
            nationalityText = itemView.findViewById(R.id.artist_nationality);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
        }

        public void bind(Artist artist, OnArtistClickListener listener) {
            nameText.setText(artist.getName());
            yearsText.setText(artist.getBirthYear() + " - " + artist.getDeathYear());
            nationalityText.setText(artist.getNationality());

            // Загружаем портрет
            if (artist.getPortraitUrl() != null && !artist.getPortraitUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(artist.getPortraitUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(portraitImage);
            }

            // Иконка избранного
            if (artist.isFavorite()) {
                favoriteIcon.setVisibility(View.VISIBLE);
            } else {
                favoriteIcon.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onArtistClick(artist);
                }
            });
        }
    }
}