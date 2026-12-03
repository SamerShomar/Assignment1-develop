package com.example.assignment_1.adapter;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assignment_1.R;
import com.example.assignment_1.data.local.entity.TaskEntity;
import com.example.assignment_1.util.ImageUtils;
import com.example.assignment_1.util.TaskUi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTicketClickListener {
        void onTicketClick(TaskEntity task, int position);
    }

    // Thumbnails are decoded off the UI thread and cached so scrolling stays smooth
    private static final int THUMB_SIZE_PX = 240;
    private static final ExecutorService imageExecutor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> thumbCache = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };

    private List<TaskEntity> taskList;
    private final OnTicketClickListener listener;

    public TaskAdapter(List<TaskEntity> taskList, OnTicketClickListener listener) {
        this.taskList = new ArrayList<>(taskList);
        this.listener = listener;
    }

    /** Replaces the list and animates only the rows that actually changed. */
    public void setTaskList(List<TaskEntity> newList) {
        final List<TaskEntity> oldList = taskList;
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return oldList.size(); }
            @Override public int getNewListSize() { return newList.size(); }

            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                return oldList.get(oldPos).getId() == newList.get(newPos).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                TaskEntity a = oldList.get(oldPos);
                TaskEntity b = newList.get(newPos);
                return Objects.equals(a.getTitle(), b.getTitle())
                        && Objects.equals(a.getLocation(), b.getLocation())
                        && Objects.equals(a.getStatus(), b.getStatus())
                        && a.getPriority() == b.getPriority()
                        && Objects.equals(a.getImagePath(), b.getImagePath());
            }
        });
        taskList = new ArrayList<>(newList);
        diff.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(taskList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivThumb;
        private final TextView tvTitle;
        private final TextView tvLocation;
        private final TextView tvPriority;
        private final TextView tvStatus;
        private final TextView tvDate;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
        }

        public void bind(final TaskEntity task, final OnTicketClickListener listener) {
            tvTitle.setText(task.getTitle());
            tvLocation.setText(task.getLocation());
            TaskUi.bindPriority(tvPriority, task.getPriority());
            TaskUi.bindStatus(tvStatus, task.getStatus());
            tvDate.setText(TaskUi.formatShortDate(itemView.getContext(), task.getCreatedAt()));
            bindThumbnail(task.getImagePath());

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onTicketClick(task, position);
                }
            });
        }

        private void bindThumbnail(String path) {
            ivThumb.setTag(path);
            Bitmap cached = path == null ? null : thumbCache.get(path);
            if (cached != null) {
                showPhoto(cached);
                return;
            }
            showPlaceholder();
            if (path == null) return;

            imageExecutor.execute(() -> {
                Bitmap bitmap = ImageUtils.loadScaled(path, THUMB_SIZE_PX);
                if (bitmap != null) thumbCache.put(path, bitmap);
                mainHandler.post(() -> {
                    // The row may have been recycled for another task while we were decoding
                    if (bitmap != null && path.equals(ivThumb.getTag())) showPhoto(bitmap);
                });
            });
        }

        private void showPhoto(Bitmap bitmap) {
            ivThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivThumb.setImageBitmap(bitmap);
        }

        private void showPlaceholder() {
            ivThumb.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivThumb.setImageResource(R.drawable.ic_image);
        }
    }
}
