package com.society.maintenance.controller;

import com.society.maintenance.model.SocietyLocation;
import com.society.maintenance.repository.SocietyLocationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/society-location")
@CrossOrigin(origins = "http://localhost:4200")
public class SocietyLocationController {

    private final SocietyLocationRepository repo;

    public SocietyLocationController(SocietyLocationRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{ownerId}")
    public ResponseEntity<?> getLocation(@PathVariable String ownerId) {
        return repo.findByOwnerId(ownerId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> saveLocation(
            @RequestBody SocietyLocation location) {

        if (location.getOwnerId() == null ||
                location.getOwnerId().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Owner ID is required."));
        }

        if (location.getLatitude() == null ||
                location.getLongitude() == null) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Latitude and longitude are required."));
        }

        SocietyLocation existing =
                repo.findByOwnerId(location.getOwnerId())
                        .orElse(new SocietyLocation());

        existing.setOwnerId(location.getOwnerId());
        existing.setLatitude(location.getLatitude());
        existing.setLongitude(location.getLongitude());
        existing.setAddress(location.getAddress());

        return ResponseEntity.ok(repo.save(existing));
    }

    @DeleteMapping("/{ownerId}")
    public ResponseEntity<?> deleteLocation(
            @PathVariable String ownerId) {

        if (repo.findByOwnerId(ownerId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteByOwnerId(ownerId);

        return ResponseEntity.ok(
                Map.of("message", "Society location removed."));
    }
}