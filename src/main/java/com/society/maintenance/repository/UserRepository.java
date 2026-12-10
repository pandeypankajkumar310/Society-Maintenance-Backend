package com.society.maintenance.repository;

import com.society.maintenance.model.User;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.List;

public interface UserRepository
        extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    List<User> findByOwnerIdAndRoleIgnoreCase(
            String ownerId,
            String role
    );

    List<User> findByRoleIgnoreCase(
            String role
    );

    List<User> findByRoleIgnoreCaseAndStatusIgnoreCase(
            String role,
            String status
    );
}