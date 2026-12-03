package com.example.assignment_1.data.local.entity;

import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.example.assignment_1.data.local.model.Priority;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "tasks")
public class TaskEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "location")
    private String location;

    @ColumnInfo(name = "status")
    private String status; // "Pending", "In Progress", "Completed"

    @ColumnInfo(name = "priority")
    private Priority priority;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    // Absolute path of the task photo, copied into the app's private storage (null = no photo)
    @Nullable
    @ColumnInfo(name = "image_path")
    private String imagePath;

    public TaskEntity(String title, String location, String status, Priority priority,
                      Date createdAt, @Nullable String imagePath) {
        this.title = title;
        this.location = location;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.imagePath = imagePath;
    }

    // Lecture 5 constructor (task without a photo)
    @Ignore
    public TaskEntity(String title, String location, String status, Priority priority, Date createdAt) {
        this(title, location, status, priority, createdAt, null);
    }

    // Standard Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Nullable
    public String getImagePath() { return imagePath; }
    public void setImagePath(@Nullable String imagePath) { this.imagePath = imagePath; }
}
