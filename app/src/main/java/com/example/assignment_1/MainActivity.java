package com.example.assignment_1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assignment_1.adapter.TaskAdapter;
import com.example.assignment_1.data.local.entity.TaskEntity;
import com.example.assignment_1.data.local.model.Priority;
import com.example.assignment_1.data.repository.TaskRepository;
import com.example.assignment_1.util.TaskUi;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.Date;

/** Screen 1: shows every task stored in Room, with a FAB that opens the add screen. */
public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "tasky_prefs";
    private static final String KEY_SEEDED = "seeded";

    private TaskRepository repository;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        View emptyState = findViewById(R.id.emptyState);
        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddTask);

        // 1. Initialize Repository
        repository = new TaskRepository(getApplication());

        // 2. Setup RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TaskAdapter(new ArrayList<>(), (task, position) -> {
            Intent intent = new Intent(MainActivity.this, TicketDetailActivity.class);
            intent.putExtra(TicketDetailActivity.EXTRA_TASK_ID, task.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Shrink the FAB to an icon while scrolling down, so it doesn't cover the cards
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (dy > 0 && fab.isExtended()) fab.shrink();
                else if (dy < 0 && !fab.isExtended()) fab.extend();
            }
        });

        fab.setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));

        applyInsets(findViewById(R.id.main), recyclerView, fab);

        // 3. Observe LiveData from Room: the list refreshes by itself after every insert/update/delete
        repository.getAllTasks().observe(this, tasks -> {
            if (tasks == null) return;
            adapter.setTaskList(tasks);
            emptyState.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
            toolbar.setSubtitle(getResources().getQuantityString(
                    R.plurals.task_count, tasks.size(), tasks.size()));
        });

        seedInitialDataOnce();
    }

    /** Lecture sample data, inserted only on the very first launch (not every time the list is empty). */
    private void seedInitialDataOnce() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_SEEDED, false)) return;
        prefs.edit().putBoolean(KEY_SEEDED, true).apply();

        repository.insert(new TaskEntity(
                "Critical Core Switch Outage",
                "Central Server Hub",
                TaskUi.STATUS_PENDING,
                Priority.CRITICAL,
                new Date()
        ));
        repository.insert(new TaskEntity(
                "Secondary Power Grid Inspection",
                "North Substation",
                TaskUi.STATUS_IN_PROGRESS,
                Priority.HIGH,
                new Date(System.currentTimeMillis() - 60_000)
        ));
    }

    private void applyInsets(View root, RecyclerView recyclerView, View fab) {
        int listBottom = recyclerView.getPaddingBottom();
        int fabMargin = ((ViewGroup.MarginLayoutParams) fab.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            recyclerView.setPadding(recyclerView.getPaddingLeft(), recyclerView.getPaddingTop(),
                    recyclerView.getPaddingRight(), listBottom + bars.bottom);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) fab.getLayoutParams();
            lp.bottomMargin = fabMargin + bars.bottom;
            fab.setLayoutParams(lp);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
