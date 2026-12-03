package com.example.assignment_1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.assignment_1.data.local.converters.Converters;
import com.example.assignment_1.data.local.model.Priority;

import org.junit.Test;

import java.util.Date;

public class ConvertersTest {

    @Test
    public void date_roundTrip() {
        Date now = new Date();
        assertEquals(now, Converters.fromTimestamp(Converters.dateToTimestamp(now)));
    }

    @Test
    public void date_null_staysNull() {
        assertNull(Converters.fromTimestamp(null));
        assertNull(Converters.dateToTimestamp(null));
    }

    @Test
    public void priority_roundTrip() {
        for (Priority p : Priority.values()) {
            assertEquals(p, Converters.fromString(Converters.priorityToString(p)));
        }
    }

    @Test
    public void priority_null_defaultsToMedium() {
        assertEquals(Priority.MEDIUM, Converters.fromString(null));
        assertEquals("MEDIUM", Converters.priorityToString(null));
    }
}
