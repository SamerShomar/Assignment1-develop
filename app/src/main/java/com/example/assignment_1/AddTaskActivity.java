package com.example.assignment_1;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.assignment_1.data.local.entity.TaskEntity;
import com.example.assignment_1.data.local.model.Priority;
import com.example.assignment_1.data.repository.TaskRepository;
import com.example.assignment_1.util.ImageUtils;
import com.example.assignment_1.util.InsetsHelper;
import com.example.assignment_1.util.TaskUi;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.Date;

/** Screen 2: lets the user enter a new task (with an optional photo) and saves it to Room. */
public class AddTaskActivity extends AppCompatActivity {

    private static final String STATE_IMAGE_PATH = "state_image_path";
    private static final int PREVIEW_SIZE_PX = 1080;

    private TaskRepository repository;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private TextInputLayout tilTitle;
    private TextInputLayout tilLocation;
    private TextInputEditText etTitle;
    private TextInputEditText etLocation;
    private ChipGroup chipGroupPriority;
    private MaterialButtonToggleGroup toggleStatus;
    private ImageView ivPhoto;
    private View photoPlaceholder;
    private CircularProgressIndicator progressPhoto;
    private MaterialButton btnRemovePhoto;
    private MaterialButton btnSave;

    /** Our private copy of the picked photo; null when no photo is chosen. */
    @Nullable
    private String imagePath;
    private boolean saved = false;

    // Android Photo Picker: no storage permission needed
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), this::onImagePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);
        InsetsHelper.padForSystemBarsAndKeyboard(findViewById(R.id.main));

        repository = new TaskRepository(getApplication());

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        tilTitle = findViewById(R.id.tilTitle);
        tilLocation = findViewById(R.id.tilLocation);
        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        chipGroupPriority = findViewById(R.id.chipGroupPriority);
        toggleStatus = findViewById(R.id.toggleStatus);
        ivPhoto = findViewById(R.id.ivPhoto);
        photoPlaceholder = findViewById(R.id.photoPlaceholder);
        progressPhoto = findViewById(R.id.progressPhoto);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        btnSave = findViewById(R.id.btnSave);

        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        findViewById(R.id.cardPhoto).setOnClickListener(v -> pickImage.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        btnRemovePhoto.setOnClickListener(v -> {
            deleteImageFile(imagePath);
            imagePath = null;
            showPhoto(null);
        });

        // Clear the error as soon as the user starts fixing the field
        clearErrorWhileTyping(etTitle, tilTitle);
        clearErrorWhileTyping(etLocation, tilLocation);

        btnSave.setOnClickListener(v -> saveTask());

        // Ask before throwing away a half-filled form
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!hasUnsavedInput()) {
                    finish();
                    return;
                }
                new MaterialAlertDialogBuilder(AddTaskActivity.this)
                        .setTitle(R.string.discard_title)
                        .setMessage(R.string.discard_message)
                        .setPositiveButton(R.string.discard, (d, w) -> finish())
                        .setNegativeButton(R.string.keep_editing, null)
                        .show();
            }
        });

        if (savedInstanceState != null) {
            imagePath = savedInstanceState.getString(STATE_IMAGE_PATH);
            showPhoto(imagePath);
        }
    }

    private void onImagePicked(@Nullable Uri uri) {
        if (uri == null) return; // user closed the picker

        setPhotoLoading(true);
        repository.runInBackground(() -> {
            String newPath = ImageUtils.copyToAppStorage(getApplicationContext(), uri);
            mainHandler.post(() -> {
                if (isDestroyed()) {
                    deleteImageFile(newPath);
                    return;
                }
                setPhotoLoading(false);
                if (newPath == null) {
                    Toast.makeText(this, R.string.error_image_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                deleteImageFile(imagePath); // replace any previously picked photo
                imagePath = newPath;
                showPhoto(imagePath);
            });
        });
    }

    private void showPhoto(@Nullable String path) {
        if (path == null) {
            ivPhoto.setImageDrawable(null);
            ivPhoto.setVisibility(View.GONE);
            btnRemovePhoto.setVisibility(View.GONE);
            photoPlaceholder.setVisibility(View.VISIBLE);
            return;
        }
        ivPhoto.setImageBitmap(ImageUtils.loadScaled(path, PREVIEW_SIZE_PX));
        ivPhoto.setVisibility(View.VISIBLE);
        btnRemovePhoto.setVisibility(View.VISIBLE);
        photoPlaceholder.setVisibility(View.GONE);
    }

    private void setPhotoLoading(boolean loading) {
        progressPhoto.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }

    private void saveTask() {
        String title = textOf(etTitle);
        String location = textOf(etLocation);

        boolean valid = true;
        if (TextUtils.isEmpty(title)) {
            tilTitle.setError(getString(R.string.error_title_required));
            valid = false;
        } else {
            tilTitle.setError(null);
        }
        if (TextUtils.isEmpty(location)) {
            tilLocation.setError(getString(R.string.error_location_required));
            valid = false;
        } else {
            tilLocation.setError(null);
        }
        if (!valid) {
            (TextUtils.isEmpty(title) ? etTitle : etLocation).requestFocus();
            return;
        }

        TaskEntity task = new TaskEntity(title, location, selectedStatus(), selectedPriority(),
                new Date(), imagePath);
        repository.insert(task);

        saved = true;
        Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
        finish(); // MainActivity's LiveData observer shows the new task automatically
    }

    private Priority selectedPriority() {
        int id = chipGroupPriority.getCheckedChipId();
        if (id == R.id.chipLow) return Priority.LOW;
        if (id == R.id.chipHigh) return Priority.HIGH;
        if (id == R.id.chipCritical) return Priority.CRITICAL;
        return Priority.MEDIUM;
    }

    private String selectedStatus() {
        int id = toggleStatus.getCheckedButtonId();
        if (id == R.id.btnInProgress) return TaskUi.STATUS_IN_PROGRESS;
        if (id == R.id.btnCompleted) return TaskUi.STATUS_COMPLETED;
        return TaskUi.STATUS_PENDING;
    }

    private boolean hasUnsavedInput() {
        return !TextUtils.isEmpty(textOf(etTitle))
                || !TextUtils.isEmpty(textOf(etLocation))
                || imagePath != null;
    }

    private static void clearErrorWhileTyping(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (layout.getError() != null) layout.setError(null);
            }
        });
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static void deleteImageFile(@Nullable String path) {
        if (path != null) {
            //noinspection ResultOfMethodCallIgnored
            new File(path).delete();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_IMAGE_PATH, imagePath);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Leaving without saving: don't keep the copied photo around
        if (isFinishing() && !saved) deleteImageFile(imagePath);
    }
}
