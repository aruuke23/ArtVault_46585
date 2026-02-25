package com.example.artvault.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.artvault.R;
import com.example.artvault.model.FactItem;

import java.util.List;

public class FactsAdapter extends RecyclerView.Adapter<FactsAdapter.FactViewHolder> {

    private final List<FactItem> facts;

    public FactsAdapter(List<FactItem> facts) {
        this.facts = facts;
    }

    @NonNull
    @Override
    public FactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fact_card, parent, false);
        return new FactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FactViewHolder holder, int position) {
        FactItem item = facts.get(position);

        holder.tvEmoji.setText(item.getEmoji());
        holder.tvTag.setText(item.getTag());
        holder.tvTitle.setText(item.getTitle());
        holder.tvFact.setText(item.getFact());

        // Загрузка картинки через Glide (тот же Glide, что уже есть в проекте)
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.ivFactImage);
        } else {
            holder.ivFactImage.setImageResource(R.drawable.ic_launcher_background);
        }

        // Анимация появления с задержкой
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationX(40f);
        holder.itemView.animate()
                .alpha(1f)
                .translationX(0f)
                .setStartDelay(position * 60L)
                .setDuration(300)
                .start();
    }

    @Override
    public int getItemCount() {
        return facts.size();
    }

    static class FactViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFactImage;
        TextView tvEmoji, tvTag, tvTitle, tvFact;

        FactViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFactImage = itemView.findViewById(R.id.ivFactImage);
            tvEmoji     = itemView.findViewById(R.id.tvEmoji);
            tvTag       = itemView.findViewById(R.id.tvTag);
            tvTitle     = itemView.findViewById(R.id.tvFactTitle);
            tvFact      = itemView.findViewById(R.id.tvFactText);
        }
    }
}