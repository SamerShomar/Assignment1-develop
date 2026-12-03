package com.example.assignment_1;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.assignment_1.data.local.entity.TaskEntity;
import com.example.assignment_1.data.repository.TaskRepository;
import com.example.assignment_1.util.ImageUtils;
import com.example.assignment_1.util.InsetsHelper;
import com.example.assignment_1.util.TaskUi;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Lecture 5 detail screen: shows one task, changes its status, and deletes it (lab exercise). */
public class TicketDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "EXTRA_TASK_ID";
    private static final int PHOTO_SIZE_PX = 1080;

    private TaskEntity currentTicket;
    private TaskRepository repository;
    private String shownImagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ticket_detail);
        InsetsHelper.padForSystemBarsAndKeyboard(findViewById(R.id.main));

        repository = new TaskRepository(getApplication());

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ImageView ivPhoto = findViewById(R.id.ivDetailPhoto);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvPriority = findViewById(R.id.tvDetailPriority);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        MaterialButton btnInProgress = findViewById(R.id.btnMarkInProgress);
        MaterialButton btnCompleted = findViewById(R.id.btnMarkCompleted);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        int taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        if (taskId == -1) {
            finish();
            return;
        }

        // Observe the task from Room, so status changes show up immediately
        repository.getTaskById(taskId).observe(this, task -> {
            if (task == null) { // deleted
                finish();
                return;
            }
            currentTicket = task;
            tvTitle.setText(task.getTitle());
            tvLocation.setText(getString(R.string.site_format, task.getLocation()));
            tvDate.setText(getString(R.string.created_format,
                    TaskUi.formatFullDate(this, task.getCreatedAt())));
            TaskUi.bindPriority(tvPriority, task.getPriority());
            TaskUi.bindStatus(tvStatus, task.getStatus());

            btnInProgress.setVisibility(TaskUi.STATUS_IN_PROGRESS.equals(task.getStatus()) ? View.GONE : View.VISIBLE);
            btnCompleted.setVisibility(TaskUi.STATUS_COMPLETED.equals(task.getStatus()) ? View.GONE : View.VISIBLE);

            String path = task.getImagePath();
            if (path == null || !path.equals(shownImagePath)) {
                shownImagePath = path;
                ivPhoto.setImageBitmap(ImageUtils.loadScaled(path, PHOTO_SIZE_PX));
                ivPhoto.setVisibility(ivPhoto.getDrawable() == null ? View.GONE : View.VISIBLE);
            }
        });

        btnInProgress.setOnClickListener(v -> updateStatus(TaskUi.STATUS_IN_PROGRESS));
        btnCompleted.setOnClickListener(v -> updateStatus(TaskUi.STATUS_COMPLETED));
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void updateStatus(String status) {
        if (currentTicket != null) {
            // Write to Room via Repository; LiveData updates this screen and MainActivity
            repository.updateStatus(currentTicket.getId(), status);
            Toast.makeText(this, getString(R.string.status_updated,
                    getString(TaskUi.statusLabel(status))), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        if (currentTicket == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    repository.delete(currentTicket);
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
