package com.bmsce.insurance.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Simple in-memory notification queue for recent policy/claim events.
 * Demonstrates Week 14 Java Concept: ArrayDeque from Java Collections Framework.
 */
@Service
public class NotificationQueueService {

    private static final int MAX_NOTIFICATIONS = 25;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Deque<String> notificationQueue = new ArrayDeque<>();

    public synchronized void pushNotification(String message) {
        if (notificationQueue.size() >= MAX_NOTIFICATIONS) {
            notificationQueue.pollFirst();
        }
        notificationQueue.offerLast("[" + LocalDateTime.now().format(FMT) + "] " + message);
    }

    public synchronized List<String> getRecentNotifications() {
        List<String> list = new ArrayList<>(notificationQueue);
        java.util.Collections.reverse(list);
        return list;
    }
}
