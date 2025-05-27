package ir.ac.kntu.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Calendar {
    public static final int TIME_SPEED = 6000;

    private static Instant start = Instant.now();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private Calendar() {
    }

    public static Instant now() {
        return Instant.ofEpochMilli(start.toEpochMilli() + (Instant.now().toEpochMilli() - start.toEpochMilli()) * TIME_SPEED);
    }

    public static String formatReadable(Instant instant) {
        return formatter.format(instant);
    }
}