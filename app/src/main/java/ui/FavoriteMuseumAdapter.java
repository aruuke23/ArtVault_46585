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
import com.example.artvault.database.FavoriteMuseum;
import com.example.artvault.viewmodel.MainViewModel;

import java.util.List;

public class FavoriteMuseumAdapter extends RecyclerView.Adapter<FavoriteMuseumAdapter.FavoriteMuseumViewHolder> {

    private List<FavoriteMuseum> favoriteMuseums;
    private OnFavoriteMuseumClickListener listener;
    private MainViewModel viewModel;

    public interface OnFavoriteMuseumClickListener {
        void onFavoriteMuseumClick(FavoriteMuseum favoriteMuseum);
    }

    public FavoriteMuseumAdapter(List<FavoriteMuseum> favoriteMuseums, OnFavoriteMuseumClickListener listener, MainViewModel viewModel) {
        this.favoriteMuseums = favoriteMuseums;
        this.listener = listener;
        this.viewModel = viewModel;
    }

    @NonNull
    @Override
    public FavoriteMuseumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_museum, parent, false);
        return new FavoriteMuseumViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteMuseumViewHolder holder, int position) {
        FavoriteMuseum favoriteMuseum = favoriteMuseums.get(position);
        holder.bind(favoriteMuseum, listener, viewModel);
    }

    @Override
    public int getItemCount() {
        return favoriteMuseums.size();
    }

    static class FavoriteMuseumViewHolder extends RecyclerView.ViewHolder {
        private ImageView museumImage;
        private TextView nameText;
        private TextView cityText;
        private TextView foundedText;
        private ImageView favoriteIcon;
        private View itemView;

        public FavoriteMuseumViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            museumImage = itemView.findViewById(R.id.museum_image);
            nameText = itemView.findViewById(R.id.museum_name);
            cityText = itemView.findViewById(R.id.museum_city);
            foundedText = itemView.findViewById(R.id.museum_founded);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
        }

        public void bind(FavoriteMuseum favoriteMuseum, OnFavoriteMuseumClickListener listener, MainViewModel viewModel) {
            nameText.setText(favoriteMuseum.getName());
            cityText.setText(favoriteMuseum.getCity() + ", " + favoriteMuseum.getCountry());
            foundedText.setText("Основан в " + favoriteMuseum.getFoundedYear());

            // Загружаем изображение
            if (favoriteMuseum.getMuseumImageUrl() != null && !favoriteMuseum.getMuseumImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(favoriteMuseum.getMuseumImageUrl())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(museumImage);
            }

            // Иконка всегда видна (в избранном она золотая)
            favoriteIcon.setVisibility(View.VISIBLE);
            favoriteIcon.setImageResource(R.drawable.ic_favorite_gold);

            // Клик по иконке избранного (удаление из избранного)
            favoriteIcon.setOnClickListener(v -> {
                if (viewModel != null) {
                    com.example.artvault.model.Museum museum = viewModel.getMuseumById(favoriteMuseum.getId());
                    if (museum != null) {
                        viewModel.toggleMuseumFavorite(museum);
                    }
                }
            });

            // Клик по всей карточке для перехода на детальный экран
            itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putInt("museumId", favoriteMuseum.getId());

                Navigation.findNavController(v)
                        .navigate(R.id.museumDetailFragment, bundle);
            });
        }
    }
}