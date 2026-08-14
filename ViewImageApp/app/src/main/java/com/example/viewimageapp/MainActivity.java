package com.example.viewimageapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "view_image_preferences";
    private static final String KEY_IMAGE_URIS = "saved_image_uris";
    private static final String KEY_CURRENT_INDEX = "current_image_index";

    private final ArrayList<ImageItem> imageList = new ArrayList<>();
    private ImageView imageView;
    private TextView imageCounter;
    private MaterialButton deleteButton;
    private int currentIndex = 0;

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                try {
                    getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    imageList.add(ImageItem.fromUri(uri.toString()));
                    saveUserImageUris();
                    currentIndex = imageList.size() - 1;
                    displayCurrentImage();
                    Toast.makeText(this, R.string.image_added, Toast.LENGTH_SHORT).show();
                } catch (SecurityException exception) {
                    Toast.makeText(this, R.string.unable_to_add_image, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        imageView = findViewById(R.id.imageView);
        imageCounter = findViewById(R.id.imageCounter);
        deleteButton = findViewById(R.id.deleteButton);

        loadImages();
        if (savedInstanceState != null) {
            currentIndex = savedInstanceState.getInt(KEY_CURRENT_INDEX, 0);
        }

        findViewById(R.id.backwardButton).setOnClickListener(view -> showPreviousImage());
        findViewById(R.id.forwardButton).setOnClickListener(view -> showNextImage());
        findViewById(R.id.addButton).setOnClickListener(view -> addImage());
        deleteButton.setOnClickListener(view -> deleteCurrentImage());
        displayCurrentImage();
    }

    private void loadImages() {
        imageList.clear();
        int[] defaultImages = {
                R.drawable.image_1, R.drawable.image_2, R.drawable.image_3,
                R.drawable.image_4, R.drawable.image_5
        };
        for (int drawableId : defaultImages) {
            imageList.add(ImageItem.fromDrawable(drawableId));
        }

        Set<String> savedUris = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getStringSet(KEY_IMAGE_URIS, new LinkedHashSet<>());
        for (String uri : savedUris) {
            imageList.add(ImageItem.fromUri(uri));
        }
    }

    private void displayCurrentImage() {
        if (imageList.isEmpty()) return;
        currentIndex = Math.max(0, Math.min(currentIndex, imageList.size() - 1));
        ImageItem item = imageList.get(currentIndex);
        imageView.setImageDrawable(null);

        if (item.isUserAdded()) {
            try {
                imageView.setImageURI(Uri.parse(item.getImageUri()));
                if (imageView.getDrawable() == null) throw new IllegalArgumentException();
            } catch (Exception exception) {
                removeInvalidImage(currentIndex);
                Toast.makeText(this, R.string.unable_to_load_image, Toast.LENGTH_SHORT).show();
                displayCurrentImage();
                return;
            }
        } else {
            imageView.setImageResource(item.getDrawableResId());
        }

        imageCounter.setText(getString(R.string.image_counter, currentIndex + 1, imageList.size()));
        deleteButton.setEnabled(item.isUserAdded());
        deleteButton.setAlpha(item.isUserAdded() ? 1f : 0.45f);
        imageView.setContentDescription(getString(R.string.image_content_description,
                currentIndex + 1, imageList.size()));
    }

    private void showNextImage() {
        currentIndex = (currentIndex + 1) % imageList.size();
        displayCurrentImage();
    }

    private void showPreviousImage() {
        currentIndex = (currentIndex - 1 + imageList.size()) % imageList.size();
        displayCurrentImage();
    }

    private void addImage() {
        imagePickerLauncher.launch(new String[]{"image/*"});
    }

    private void deleteCurrentImage() {
        ImageItem item = imageList.get(currentIndex);
        if (!item.isUserAdded()) {
            Toast.makeText(this, R.string.default_image_delete_error, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirmation_title)
                .setMessage(R.string.delete_confirmation_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    imageList.remove(currentIndex);
                    if (currentIndex >= imageList.size()) currentIndex = 0;
                    saveUserImageUris();
                    displayCurrentImage();
                    Toast.makeText(this, R.string.image_deleted, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void removeInvalidImage(int index) {
        if (imageList.get(index).isUserAdded()) {
            imageList.remove(index);
            if (currentIndex >= imageList.size()) currentIndex = 0;
            saveUserImageUris();
        }
    }

    private void saveUserImageUris() {
        Set<String> uris = new LinkedHashSet<>();
        for (ImageItem item : imageList) {
            if (item.isUserAdded()) uris.add(item.getImageUri());
        }
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        preferences.edit().putStringSet(KEY_IMAGE_URIS, uris).apply();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CURRENT_INDEX, currentIndex);
    }
}
