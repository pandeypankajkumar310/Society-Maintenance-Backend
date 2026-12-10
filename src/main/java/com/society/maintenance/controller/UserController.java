package com.society.maintenance.controller;

import com.society.maintenance.model.Notification;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.NotificationRepository;
import com.society.maintenance.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;
    private final NotificationRepository notificationRepository;

    public UserController(
            UserRepository repo,
            BCryptPasswordEncoder encoder,
            NotificationRepository notificationRepository) {

        this.repo = repo;
        this.encoder = encoder;
        this.notificationRepository = notificationRepository;
    }

    // =====================================================
    // ALL USERS
    // =====================================================

    @GetMapping
    public List<User> all(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String ownerId) {

        if (role != null && !role.isBlank()) {

            if (ownerId != null && !ownerId.isBlank()) {

                return repo.findByOwnerIdAndRoleIgnoreCase(
                        ownerId,
                        role
                );
            }

            return repo.findByRoleIgnoreCase(role);
        }

        return repo.findAll();
    }

    // =====================================================
    // ALL OWNERS
    // =====================================================

    @GetMapping("/owners")
    public List<User> owners() {

        return repo.findByRoleIgnoreCase("OWNER");
    }

    // =====================================================
    // PENDING OWNER REQUESTS
    // =====================================================

    @GetMapping("/owner-requests")
    public List<User> ownerRequests() {

        return repo.findByRoleIgnoreCaseAndStatusIgnoreCase(
                "OWNER",
                "PENDING"
        );
    }

    // =====================================================
    // APPROVE OWNER
    // =====================================================

    @PutMapping("/owner-requests/{id}/approve")
    public ResponseEntity<?> approveOwner(
            @PathVariable String id) {

        return repo.findById(id)
                .map(user -> {

                    // Make sure selected user is OWNER
                    if (!"OWNER".equalsIgnoreCase(
                            user.getRole())) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        Map.of(
                                                "message",
                                                "This user is not an owner."
                                        )
                                );
                    }

                    // Change status
                    user.setStatus("APPROVED");

                    // Save updated owner
                    repo.save(user);

                    // =================================================
                    // CREATE APPROVAL NOTIFICATION
                    // =================================================

                    Notification notification = new Notification(
                            user.getId(),
                            "Account Approved!",
                            "Congratulations! Your Owner account has been approved by the Society Administrator.",
                            "SUCCESS"
                    );

                    notificationRepository.save(notification);

                    // Return response
                    return ResponseEntity.ok(
                            Map.of(
                                    "message",
                                    "Owner approved successfully.",
                                    "status",
                                    "APPROVED"
                            )
                    );
                })
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }

    // =====================================================
    // REJECT OWNER
    // =====================================================

    @PutMapping("/owner-requests/{id}/reject")
    public ResponseEntity<?> rejectOwner(
            @PathVariable String id) {

        return repo.findById(id)
                .map(user -> {

                    // Make sure selected user is OWNER
                    if (!"OWNER".equalsIgnoreCase(
                            user.getRole())) {

                        return ResponseEntity
                                .badRequest()
                                .body(
                                        Map.of(
                                                "message",
                                                "This user is not an owner."
                                        )
                                );
                    }

                    // Change status
                    user.setStatus("REJECTED");

                    // Save updated owner
                    repo.save(user);

                    // =================================================
                    // CREATE REJECTION NOTIFICATION
                    // =================================================

                    Notification notification = new Notification(
                            user.getId(),
                            "Registration Request Rejected",
                            "Your Owner registration request has been rejected by the Society Administrator.",
                            "ERROR"
                    );

                    notificationRepository.save(notification);

                    // Return response
                    return ResponseEntity.ok(
                            Map.of(
                                    "message",
                                    "Owner request rejected.",
                                    "status",
                                    "REJECTED"
                            )
                    );
                })
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }

    // =====================================================
    // ADMIN CREATE CLIENT / OWNER
    // =====================================================

    record MemberRequest(
            String name,
            String email,
            String phone,
            String password,
            String role,
            String ownerId
    ) {}

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody MemberRequest r) {

        // Check email
        if (r.email() == null ||
                r.email().isBlank() ||
                repo.findByEmail(
                        r.email().trim().toLowerCase()
                ).isPresent()) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Valid unique email is required."
                            )
                    );
        }

        // Determine role
        String role =
                r.role() == null ||
                r.role().isBlank()
                        ? "CLIENT"
                        : r.role().toUpperCase();

        // Only CLIENT / OWNER
        if (!List.of("CLIENT", "OWNER").contains(role)) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Only CLIENT or OWNER accounts can be created here."
                            )
                    );
        }

        // Client must belong to an owner
        if ("CLIENT".equals(role) &&
                (r.ownerId() == null ||
                        r.ownerId().isBlank())) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Owner is required for a client account."
                            )
                    );
        }

        // Owner cannot belong to another owner
        if ("OWNER".equals(role) &&
                r.ownerId() != null &&
                !r.ownerId().isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Owner account cannot belong to another owner."
                            )
                    );
        }

        // Create User
        User u = new User();

        u.setName(
                r.name() == null
                        ? ""
                        : r.name().trim()
        );

        u.setEmail(
                r.email()
                        .trim()
                        .toLowerCase()
        );

        u.setPhone(r.phone());

        // Password
        u.setPassword(
                encoder.encode(
                        r.password() == null ||
                        r.password().isBlank()
                                ? "member123"
                                : r.password()
                )
        );

        // Role
        u.setRole(role);

        // Owner ID only for CLIENT
        u.setOwnerId(
                "CLIENT".equals(role)
                        ? r.ownerId()
                        : null
        );

        /*
         * Admin-created accounts are already approved.
         */
        u.setStatus("APPROVED");

        // Save
        return ResponseEntity.ok(
                repo.save(u)
        );
    }

    // =====================================================
    // UPDATE
    // =====================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @RequestBody MemberRequest r) {

        return repo.findById(id)
                .map(u -> {

                    // Update basic information
                    u.setName(r.name());
                    u.setPhone(r.phone());

                    // Update role if provided
                    if (r.role() != null &&
                            !r.role().isBlank()) {

                        String role =
                                r.role().toUpperCase();

                        // Validate role
                        if (!List.of(
                                "CLIENT",
                                "OWNER"
                        ).contains(role)) {

                            return ResponseEntity
                                    .badRequest()
                                    .body(
                                            Map.of(
                                                    "message",
                                                    "Invalid role."
                                            )
                                    );
                        }

                        u.setRole(role);

                        // Owner ID only for CLIENT
                        u.setOwnerId(
                                "CLIENT".equals(role)
                                        ? r.ownerId()
                                        : null
                        );
                    }

                    // Update password only when supplied
                    if (r.password() != null &&
                            !r.password().isBlank()) {

                        u.setPassword(
                                encoder.encode(
                                        r.password()
                                )
                        );
                    }

                    /*
                     * If old owner has no status,
                     * make it approved.
                     */
                    if (u.getStatus() == null ||
                            u.getStatus().isBlank()) {

                        u.setStatus("APPROVED");
                    }

                    return ResponseEntity.ok(
                            repo.save(u)
                    );
                })
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }

    // =====================================================
    // DELETE
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id) {

        if (!repo.existsById(id)) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        repo.deleteById(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}