package com.society.maintenance.repository;

import com.society.maintenance.model.SocietyLocation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SocietyLocationRepository
        extends MongoRepository<SocietyLocation, String> {

    Optional<SocietyLocation> findByOwnerId(String ownerId);

    void deleteByOwnerId(String ownerId);
}