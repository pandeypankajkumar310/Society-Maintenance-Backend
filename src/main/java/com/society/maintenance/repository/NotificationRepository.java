package com.society.maintenance.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.society.maintenance.model.Notification;

public interface NotificationRepository
        extends MongoRepository<Notification, String> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(
            String userId);

    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(
            String userId);
}