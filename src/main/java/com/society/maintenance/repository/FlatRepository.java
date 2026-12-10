package com.society.maintenance.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.society.maintenance.model.Flat;

public interface FlatRepository
        extends MongoRepository<Flat, String> {

    List<Flat> findByStatusIgnoreCase(String status);

    List<Flat> findByOwnerId(String ownerId);
}