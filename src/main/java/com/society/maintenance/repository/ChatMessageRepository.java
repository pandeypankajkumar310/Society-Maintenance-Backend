package com.society.maintenance.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.society.maintenance.model.ChatMessage;

public interface ChatMessageRepository
        extends MongoRepository<ChatMessage, String> {

    List<ChatMessage> findAllByOrderByCreatedAtAsc();
    List<ChatMessage> findByOwnerIdOrderByCreatedAtAsc(String ownerId);
}