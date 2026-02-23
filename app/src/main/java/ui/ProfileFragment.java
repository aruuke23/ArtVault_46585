package com.example.artvault.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.artvault.R;
import com.example.artvault.viewmodel.MainViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private MainViewModel viewModel;
    private TextView statsText;
    private TextView userNameText;
    private TextView userTitleText;
    private ImageView editNameButton;
    private LinearLayout achievement1, achievement2, achievement3;
    private SwitchCompat themeSwitch;
    private SwitchCompat notificationsSwitch;
    private TextView languageText;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireActivity().getSharedPreferences("ArtVaultPrefs", Context.MODE_PRIVATE);

        initViews(view);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        loadStats();
        loadUserName();
        setupClickListeners();
    }

    private void initViews(View view) {
        statsText = view.findViewById(R.id.stats_text);
        userNameText = view.findViewById(R.id.user_name);
        userTitleText = view.findViewById(R.id.user_title);
        editNameButton = view.findViewById(R.id.edit_name_button);

        achievement1 = view.findViewById(R.id.achievement_1);
        achievement2 = view.findViewById(R.id.achievement_2);
        achievement3 = view.findViewById(R.id.achievement_3);

        themeSwitch = view.findViewById(R.id.theme_switch);
        notificationsSwitch = view.findViewById(R.id.notifications_switch);
        languageText = view.findViewById(R.id.language_text);
    }

    private void loadStats() {
        viewModel.getFavoriteArtworks().observe(getViewLifecycleOwner(), artworks -> {
            viewModel.getFavoriteMuseums().observe(getViewLifecycleOwner(), museums -> {
                viewModel.getFavoriteArtists().observe(getViewLifecycleOwner(), artists -> {
                    String stats = "   🖼️ Картин: " + artworks.size() + "\n" +
                            "   🏛️ Музеев: " + museums.size() + "\n" +
                            "   👨‍🎨 Художников: " + artists.size();

                    statsText.setText(stats);
                });
            });
        });
    }

    private void loadUserName() {
        String name = sharedPreferences.getString("user_name", "ArtLover2024");
        String title = sharedPreferences.getString("user_title", "Ценитель искусства");

        userNameText.setText(name);
        userTitleText.setText(title);

        boolean isDarkMode = sharedPreferences.getBoolean("dark_mode", true);
        themeSwitch.setChecked(isDarkMode);

        boolean notificationsEnabled = sharedPreferences.getBoolean("notifications", true);
        notificationsSwitch.setChecked(notificationsEnabled);
    }

    private void setupClickListeners() {
        editNameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditNameDialog();
            }
        });

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }

            Toast.makeText(getContext(),
                    isChecked ? "Тёмная тема включена" : "Светлая тема включена",
                    Toast.LENGTH_SHORT).show();
        });

        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Уведомления включены" : "Уведомления выключены",
                    Toast.LENGTH_SHORT).show();
        });

        languageText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLanguageDialog();
            }
        });

        achievement1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "Коллекционер: соберите 5 картин в избранном", Toast.LENGTH_SHORT).show();
            }
        });

        achievement2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "Исследователь: добавьте 3 музея в избранное", Toast.LENGTH_SHORT).show();
            }
        });

        achievement3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "Знаток: добавьте 3 художников в избранное", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditNameDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_name, null);

        EditText nameInput = dialogView.findViewById(R.id.name_input);
        EditText titleInput = dialogView.findViewById(R.id.title_input);
        MaterialButton saveButton = dialogView.findViewById(R.id.save_button);
        MaterialButton cancelButton = dialogView.findViewById(R.id.cancel_button);

        nameInput.setText(userNameText.getText());
        titleInput.setText(userTitleText.getText());

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = nameInput.getText().toString().trim();
                String newTitle = titleInput.getText().toString().trim();

                if (!newName.isEmpty()) {
                    userNameText.setText(newName);
                    sharedPreferences.edit().putString("user_name", newName).apply();
                }

                if (!newTitle.isEmpty()) {
                    userTitleText.setText(newTitle);
                    sharedPreferences.edit().putString("user_title", newTitle).apply();
                }

                dialog.dismiss();
                Toast.makeText(getContext(), "Профиль обновлён", Toast.LENGTH_SHORT).show();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.setContentView(dialogView);
        dialog.show();
    }

    private void showLanguageDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_language, null);

        LinearLayout russianOption = dialogView.findViewById(R.id.russian_option);
        LinearLayout englishOption = dialogView.findViewById(R.id.english_option);

        russianOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                languageText.setText("🌐 Язык: Русский");
                sharedPreferences.edit().putString("language", "ru").apply();
                dialog.dismiss();
                Toast.makeText(getContext(), "Язык изменён на Русский", Toast.LENGTH_SHORT).show();
            }
        });

        englishOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                languageText.setText("🌐 Language: English");
                sharedPreferences.edit().putString("language", "en").apply();
                dialog.dismiss();
                Toast.makeText(getContext(), "Language changed to English", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.setContentView(dialogView);
        dialog.show();
    }
}