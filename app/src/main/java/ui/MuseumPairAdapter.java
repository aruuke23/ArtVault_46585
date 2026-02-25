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
import com.example.artvault.model.Museum;

import java.util.List;

/**
 * Адаптер «2 строки» для горизонтального скролла музеев.
 * Каждый ViewHolder = колонка из 2 карточек (верхняя + нижняя).
 * При чётном числе музеев нижняя карточка последней колонки скрывается.
 */
public class MuseumPairAdapter extends RecyclerView.Adapter<MuseumPairAdapter.PairViewHolder> {

    public interface OnMuseumClickListener {
        void onMuseumClick(Museum museum);
    }

    private final List<Museum> museums;
    private final OnMuseumClickListener listener;

    public MuseumPairAdapter(List<Museum> museums, OnMuseumClickListener listener) {
        this.museums = museums;
        this.listener = listener;
    }

    // Количество колонок = ceil(size / 2)
    @Override
    public int getItemCount() {
        return (museums.size() + 1) / 2;
    }

    @NonNull
    @Override
    public PairViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_museum_pair, parent, false);
        return new PairViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PairViewHolder holder, int position) {
        int topIndex    = position * 2;
        int bottomIndex = topIndex + 1;

        // ── Верхняя карточка ──────────────────────────────────────────────
        Museum topMuseum = museums.get(topIndex);
        bindMuseumCard(
                holder.ivTopImage, holder.tvTopEmoji,
                holder.tvTopName,  holder.tvTopCity,
                holder.cardTop,    topMuseum
        );

        // ── Нижняя карточка ───────────────────────────────────────────────
        if (bottomIndex < museums.size()) {
            holder.cardBottom.setVisibility(View.VISIBLE);
            Museum bottomMuseum = museums.get(bottomIndex);
            bindMuseumCard(
                    holder.ivBottomImage, holder.tvBottomEmoji,
                    holder.tvBottomName,  holder.tvBottomCity,
                    holder.cardBottom,    bottomMuseum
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

    private void bindMuseumCard(ImageView ivImage, TextView tvEmoji,
                                TextView tvName, TextView tvCity,
                                CardView card, Museum museum) {
        tvEmoji.setText(museum.getEmoji());
        tvName.setText(museum.getName());
        tvCity.setText(museum.getCity() + ", " + museum.getCountry());

        if (museum.getMuseumImageUrl() != null && !museum.getMuseumImageUrl().isEmpty()) {
            Glide.with(ivImage.getContext())
                    .load(museum.getMuseumImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(ivImage);
        } else {
            ivImage.setImageResource(R.drawable.ic_launcher_background);
        }

        card.setOnClickListener(v -> {
            if (listener != null) listener.onMuseumClick(museum);
        });
    }

    static class PairViewHolder extends RecyclerView.ViewHolder {
        CardView  cardTop, cardBottom;
        ImageView ivTopImage, ivBottomImage;
        TextView  tvTopEmoji, tvTopName, tvTopCity;
        TextView  tvBottomEmoji, tvBottomName, tvBottomCity;

        PairViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTop        = itemView.findViewById(R.id.cardTop);
            cardBottom     = itemView.findViewById(R.id.cardBottom);
            ivTopImage     = itemView.findViewById(R.id.ivTopImage);
            ivBottomImage  = itemView.findViewById(R.id.ivBottomImage);
            tvTopEmoji     = itemView.findViewById(R.id.tvTopEmoji);
            tvTopName      = itemView.findViewById(R.id.tvTopName);
            tvTopCity      = itemView.findViewById(R.id.tvTopCity);
            tvBottomEmoji  = itemView.findViewById(R.id.tvBottomEmoji);
            tvBottomName   = itemView.findViewById(R.id.tvBottomName);
            tvBottomCity   = itemView.findViewById(R.id.tvBottomCity);
        }
    }
}