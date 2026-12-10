package com.society.maintenance.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.society.maintenance.model.Notification;
import com.society.maintenance.repository.NotificationRepository;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    private final NotificationRepository repo;

    public NotificationController(
            NotificationRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/user/{userId}")
    public List<Notification> getUserNotifications(
            @PathVariable String userId) {

        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @GetMapping("/user/{userId}/unread")
    public List<Notification> getUnreadNotifications(
            @PathVariable String userId) {

        return repo
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(
                        userId);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(
            @PathVariable String id) {

        return repo.findById(id)
                .map(notification -> {

                    notification.setRead(true);

                    repo.save(notification);

                    return ResponseEntity.ok(
                            Map.of(
                                    "message",
                                    "Notification marked as read."
                            )
                    );
                })
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(
            @PathVariable String userId) {

        List<Notification> notifications =
                repo.findByUserIdOrderByCreatedAtDesc(userId);

        notifications.forEach(n -> n.setRead(true));

        repo.saveAll(notifications);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "All notifications marked as read."
                )
        );
    }
}