package com.example.assignment_1.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.assignment_1.data.local.AppDatabase;
import com.example.assignment_1.data.local.dao.TaskDao;
import com.example.assignment_1.data.local.entity.TaskEntity;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    // One shared pool for all repositories, so screens don't each leak their own threads
    private static final ExecutorService executorService = Executors.newFixedThreadPool(2);

    private final TaskDao taskDao;
    private final LiveData<List<TaskEntity>> allTasks;

    public TaskRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.taskDao = db.taskDao();
        this.allTasks = taskDao.getAllTasksLive();
    }

    // Observed directly by UI (Runs on Room's internal background thread automatically)
    public LiveData<List<TaskEntity>> getAllTasks() {
        return allTasks;
    }

    public LiveData<List<TaskEntity>> getTasksByStatus(String status) {
        return taskDao.getTasksByStatusLive(status);
    }

    public LiveData<TaskEntity> getTaskById(int taskId) {
        return taskDao.getTaskByIdLive(taskId);
    }

    // Write operations must be dispatched to our background thread
    public void insert(TaskEntity task) {
        executorService.execute(() -> taskDao.insert(task));
    }

    public void update(TaskEntity task) {
        executorService.execute(() -> taskDao.update(task));
    }

    public void updateStatus(int taskId, String newStatus) {
        executorService.execute(() -> taskDao.updateStatus(taskId, newStatus));
    }

    public void delete(TaskEntity task) {
        executorService.execute(() -> {
            taskDao.delete(task);
            // Remove the task's photo file too, so deleted tasks don't leave images behind
            if (task.getImagePath() != null) {
                //noinspection ResultOfMethodCallIgnored
                new File(task.getImagePath()).delete();
            }
        });
    }

    // Runs any background work (e.g. copying a picked image) on the repository's thread pool
    public void runInBackground(Runnable work) {
        executorService.execute(work);
    }
}
