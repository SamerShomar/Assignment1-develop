package com.example.assignment_1.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.assignment_1.data.local.entity.TaskEntity;

import java.util.List;

@Dao
public interface TaskDao {

    // OnConflictStrategy.REPLACE handles upserts (insert or update on ID match)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    // --- Lecture 4 (Intro to Room): plain queries, must be called from a background thread ---
    // Room validates these SQL statements at COMPILE TIME!
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    List<TaskEntity> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    TaskEntity getTaskById(int taskId);

    // --- Lecture 5: Returning LiveData makes this query automatically reactive and thread-safe! ---
    @Query("SELECT * FROM tasks ORDER BY created_at DESC")
    LiveData<List<TaskEntity>> getAllTasksLive();

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY created_at DESC")
    LiveData<List<TaskEntity>> getTasksByStatusLive(String status);

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    LiveData<TaskEntity> getTaskByIdLive(int taskId);

    @Query("UPDATE tasks SET status = :newStatus WHERE id = :taskId")
    void updateStatus(int taskId, String newStatus);
}
