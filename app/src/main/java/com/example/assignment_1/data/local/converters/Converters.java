package com.example.assignment_1.data.local.converters;

import androidx.room.TypeConverter;

import com.example.assignment_1.data.local.model.Priority;

import java.util.Date;

public class Converters {

    // --- Date Converters (Date <-> Long Timestamp) ---
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    // --- Enum Converters (Priority <-> String) ---
    @TypeConverter
    public static Priority fromString(String value) {
        return value == null ? Priority.MEDIUM : Priority.valueOf(value);
    }

    @TypeConverter
    public static String priorityToString(Priority priority) {
        return priority == null ? Priority.MEDIUM.name() : priority.name();
    }
}
