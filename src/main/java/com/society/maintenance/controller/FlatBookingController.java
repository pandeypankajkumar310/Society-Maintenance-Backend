package com.society.maintenance.controller;

import com.society.maintenance.model.Flat;
import com.society.maintenance.model.FlatBooking;
import com.society.maintenance.repository.FlatBookingRepository;
import com.society.maintenance.repository.FlatRepository;
import com.society.maintenance.repository.SocietyLocationRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/flat-bookings")
@CrossOrigin(origins = "http://localhost:4200")
public class FlatBookingController {

    private final FlatBookingRepository bookings;
    private final FlatRepository flats;
    private final SocietyLocationRepository societyLocations;

    public FlatBookingController(
            FlatBookingRepository bookings,
            FlatRepository flats,
            SocietyLocationRepository societyLocations) {

        this.bookings = bookings;
        this.flats = flats;
        this.societyLocations = societyLocations;
    }

    @GetMapping
    public List<FlatBooking> all(
            @RequestParam(required = false) String ownerId) {

        return ownerId == null || ownerId.isBlank()
                ? bookings.findAllByOrderByRequestedAtDesc()
                : bookings.findByOwnerIdOrderByRequestedAtDesc(ownerId);
    }

    @GetMapping("/client/{email}")
    public List<FlatBooking> client(
            @PathVariable String email) {

        return bookings.findByClientEmailOrderByRequestedAtDesc(email);
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody FlatBooking b) {

        if (b.getFlatId() == null
                || b.getClientEmail() == null
                || b.getClientEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Flat and client details are required."
                    ));
        }

        return flats.findById(b.getFlatId()).map(f -> {

            if (!"AVAILABLE".equalsIgnoreCase(f.getStatus())) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "This flat is no longer available."
                        ));
            }

            if (bookings.existsByFlatIdAndStatusIn(
                    f.getId(),
                    List.of("PENDING", "APPROVED"))) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "This flat already has a booking request."
                        ));
            }

            // =========================
            // SOCIETY LOCATION CHECK
            // =========================

            if (f.getOwnerId() == null
                    || f.getOwnerId().isBlank()
                    || societyLocations.findByOwnerId(f.getOwnerId()).isEmpty()) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "Society location is not set. Booking is unavailable."
                        ));
            }

            b.setFlatNumber(f.getFlatNumber());
            b.setBuilding(f.getBuilding());
            b.setOwnerId(f.getOwnerId());
            b.setStatus("PENDING");
            b.setRequestedAt(LocalDateTime.now());

            return ResponseEntity.ok(bookings.save(b));

        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> status(
            @PathVariable String id,
            @RequestParam String status) {

        String s = status.toUpperCase();

        if (!Set.of("PENDING", "APPROVED", "REJECTED").contains(s)) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Invalid status."
                    ));
        }

        return bookings.findById(id).map(b -> {

            Flat f = flats.findById(b.getFlatId()).orElse(null);

            if (f == null) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "Flat not found."
                        ));
            }

            // =========================
            // APPROVED
            // =========================

            if ("APPROVED".equals(s)) {

                if (!"AVAILABLE".equalsIgnoreCase(f.getStatus())) {

                    return ResponseEntity.badRequest()
                            .body(Map.of(
                                    "message",
                                    "Flat is no longer available."
                            ));
                }

                f.setStatus("BOOKED");
                flats.save(f);
            }

            // =========================
            // REJECTED
            // =========================

            if ("REJECTED".equals(s)) {

                // Rejected request ke baad
                // flat dobara available hoga
                f.setStatus("AVAILABLE");
                flats.save(f);
            }

            b.setStatus(s);

            return ResponseEntity.ok(bookings.save(b));

        }).orElse(ResponseEntity.notFound().build());
    }
}