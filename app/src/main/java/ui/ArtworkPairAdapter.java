package com.example.artvault.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.artvault.R;
import com.example.artvault.model.Artwork;

import java.util.List;

/**
 * Адаптер «2 строки» для горизонтального скролла картин.
 * Каждый ViewHolder = колонка из 2 карточек (верхняя + нижняя).
 */
public class ArtworkPairAdapter extends RecyclerView.Adapter<ArtworkPairAdapter.PairViewHolder> {

    public interface OnArtworkClickListener {
        void onArtworkClick(Artwork artwork);
    }

    private final List<Artwork> artworks;
    private final OnArtworkClickListener listener;

    public ArtworkPairAdapter(List<Artwork> artworks, OnArtworkClickListener listener) {
        this.artworks = artworks;
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return (artworks.size() + 1) / 2;
    }

    @NonNull
    @Override
    public PairViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artwork_pair, parent, false);
        return new PairViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PairViewHolder holder, int position) {
        int topIndex    = position * 2;
        int bottomIndex = topIndex + 1;

        // ── Верхняя карточка ──────────────────────────────────────────────
        Artwork topArtwork = artworks.get(topIndex);
        bindArtworkCard(
                holder.ivTopImage, holder.tvTopStyle,
                holder.tvTopTitle, holder.tvTopArtist,
                holder.cardTop,    topArtwork
        );

        // ── Нижняя карточка ───────────────────────────────────────────────
        if (bottomIndex < artworks.size()) {
            holder.cardBottom.setVisibility(View.VISIBLE);
            Artwork bottomArtwork = artworks.get(bottomIndex);
            bindArtworkCard(
                    holder.ivBottomImage, holder.tvBottomStyle,
                    holder.tvBottomTitle, holder.tvBottomArtist,
                    holder.cardBottom,    bottomArtwork
            );
        } else {
            holder.cardBottom.setVisibility(View.INVISIBLE);
        }

        // Анимация появления колонки
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationX(40f);
        holder.itemView.animate()
                .alpha(1f)
                .translationX(0f)
                .setStartDelay(position * 80L)
                .setDuration(350)
                .start();
    }

    private void bindArtworkCard(ImageView ivImage, TextView tvStyle,
                                 TextView tvTitle, TextView tvArtist,
                                 CardView card, Artwork artwork) {
        tvStyle.setText(artwork.getStyle());
        tvTitle.setText(artwork.getTitle());
        tvArtist.setText(artwork.getArtist() + ", " + artwork.getYear());

        if (artwork.getImageUrl() != null && !artwork.getImageUrl().isEmpty()) {
            Glide.with(ivImage.getContext())
                    .load(artwork.getImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(ivImage);
        } else {
            ivImage.setImageResource(R.drawable.ic_launcher_background);
        }

        card.setOnClickListener(v -> {
            if (listener != null) listener.onArtworkClick(artwork);
        });
    }

    static class PairViewHolder extends RecyclerView.ViewHolder {
        CardView  cardTop, cardBottom;
        ImageView ivTopImage, ivBottomImage;
        TextView  tvTopStyle, tvTopTitle, tvTopArtist;
        TextView  tvBottomStyle, tvBottomTitle, tvBottomArtist;

        PairViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTop         = itemView.findViewById(R.id.cardTop);
            cardBottom      = itemView.findViewById(R.id.cardBottom);
            ivTopImage      = itemView.findViewById(R.id.ivTopImage);
            ivBottomImage   = itemView.findViewById(R.id.ivBottomImage);
            tvTopStyle      = itemView.findViewById(R.id.tvTopStyle);
            tvTopTitle      = itemView.findViewById(R.id.tvTopTitle);
            tvTopArtist     = itemView.findViewById(R.id.tvTopArtist);
            tvBottomStyle   = itemView.findViewById(R.id.tvBottomStyle);
            tvBottomTitle   = itemView.findViewById(R.id.tvBottomTitle);
            tvBottomArtist  = itemView.findViewById(R.id.tvBottomArtist);
        }
    }
}