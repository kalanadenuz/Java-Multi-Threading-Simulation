package common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * Synchronized to guarantee atomic console printing across concurrent threads.
     */
    public static synchronized void log(String tag, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String threadId = Thread.currentThread().getName();
        System.out.printf("[%s] [%s] [%s] %s%n", timestamp, threadId, tag, message);
    }
}
