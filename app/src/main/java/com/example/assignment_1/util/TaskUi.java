package com.example.assignment_1.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.format.DateUtils;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.assignment_1.R;
import com.example.assignment_1.data.local.model.Priority;

import java.util.Date;

/** Shared labels and colours for priority and status, so the list and detail screens match. */
public final class TaskUi {

    // Status values stored in the "status" column (same strings as the lecture)
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";

    private TaskUi() {}

    public static void bindPriority(TextView badge, Priority priority) {
        Context c = badge.getContext();
        badge.setText(priorityLabel(priority));
        badge.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(c, priorityColor(priority))));
    }

    public static void bindStatus(TextView view, String status) {
        Context c = view.getContext();
        view.setText("● " + c.getString(statusLabel(status)));
        view.setTextColor(ContextCompat.getColor(c, statusColor(status)));
    }

    public static String formatShortDate(Context context, Date date) {
        if (date == null) return "";
        return DateUtils.formatDateTime(context, date.getTime(),
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH);
    }

    public static String formatFullDate(Context context, Date date) {
        if (date == null) return "";
        return DateUtils.formatDateTime(context, date.getTime(),
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                        | DateUtils.FORMAT_ABBREV_MONTH | DateUtils.FORMAT_SHOW_TIME);
    }

    @StringRes
    public static int priorityLabel(Priority priority) {
        if (priority == null) return R.string.priority_medium;
        switch (priority) {
            case LOW: return R.string.priority_low;
            case HIGH: return R.string.priority_high;
            case CRITICAL: return R.string.priority_critical;
            default: return R.string.priority_medium;
        }
    }

    @ColorRes
    private static int priorityColor(Priority priority) {
        if (priority == null) return R.color.priority_medium;
        switch (priority) {
            case LOW: return R.color.priority_low;
            case HIGH: return R.color.priority_high;
            case CRITICAL: return R.color.priority_critical;
            default: return R.color.priority_medium;
        }
    }

    @StringRes
    public static int statusLabel(String status) {
        if (STATUS_IN_PROGRESS.equals(status)) return R.string.status_in_progress;
        if (STATUS_COMPLETED.equals(status)) return R.string.status_completed;
        return R.string.status_pending;
    }

    @ColorRes
    private static int statusColor(String status) {
        if (STATUS_IN_PROGRESS.equals(status)) return R.color.status_in_progress;
        if (STATUS_COMPLETED.equals(status)) return R.color.status_completed;
        return R.color.status_pending;
    }
}
