package com.society.maintenance.controller;

import com.society.maintenance.model.User;
import com.society.maintenance.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    public AuthController(
            UserRepository userRepository,
            BCryptPasswordEncoder encoder) {

        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    // =====================================================
    // CLIENT REGISTER REQUEST
    // =====================================================

    record RegisterRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String phone,
            String ownerId,
            @Size(min = 6) String password
    ) {}

    // =====================================================
    // OWNER REGISTER REQUEST
    // =====================================================

    record OwnerRegisterRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String phone,
            @Size(min = 6) String password
    ) {}

    // =====================================================
    // LOGIN REQUEST
    // =====================================================

    record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    // =====================================================
    // CLIENT REGISTRATION
    // =====================================================

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "An account with this email already exists."
                    ));
        }

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone().trim());
        user.setPassword(
                encoder.encode(request.password())
        );

        user.setRole("CLIENT");

        user.setOwnerId(request.ownerId());

        // Client account is directly approved
        user.setStatus("APPROVED");

        userRepository.save(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message",
                        "Account created successfully. Please sign in.",
                        "email",
                        email
                ));
    }

    // =====================================================
    // OWNER REGISTRATION
    // =====================================================

    @PostMapping("/owner-register")
    public ResponseEntity<?> ownerRegister(
            @Valid @RequestBody OwnerRegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "An account with this email already exists."
                    ));
        }

        User owner = new User();

        owner.setName(request.name().trim());
        owner.setEmail(email);
        owner.setPhone(request.phone().trim());

        owner.setPassword(
                encoder.encode(request.password())
        );

        owner.setRole("OWNER");

        owner.setOwnerId(null);

        // IMPORTANT:
        // Owner cannot login until admin approves.
        owner.setStatus("PENDING");

        userRepository.save(owner);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message",
                        "Owner account request submitted successfully. Please wait for admin approval.",
                        "email",
                        email,
                        "status",
                        "PENDING"
                ));
    }

    // =====================================================
    // LOGIN
    // =====================================================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        return userRepository.findByEmail(email)

                .map(user -> {

                    // Password check
                    if (!encoder.matches(
                            request.password(),
                            user.getPassword())) {

                        return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of(
                                        "message",
                                        "Invalid email or password."
                                ));
                    }

                    String role = user.getRole();

                    /*
                     * Existing old users may not have status
                     * because status field was added now.
                     *
                     * Treat old accounts as APPROVED.
                     */
                    String status = user.getStatus();

                    if (status == null || status.isBlank()) {
                        status = "APPROVED";
                    }

                    // =================================================
                    // OWNER APPROVAL CHECK
                    // =================================================

                    if ("OWNER".equalsIgnoreCase(role)) {

                        if ("PENDING".equalsIgnoreCase(status)) {

                            return ResponseEntity
                                    .status(HttpStatus.FORBIDDEN)
                                    .body(Map.of(
                                            "message",
                                            "Your owner account is waiting for admin approval.",
                                            "status",
                                            "PENDING"
                                    ));
                        }

                        if ("REJECTED".equalsIgnoreCase(status)) {

                            return ResponseEntity
                                    .status(HttpStatus.FORBIDDEN)
                                    .body(Map.of(
                                            "message",
                                            "Your owner registration request has been rejected by admin.",
                                            "status",
                                            "REJECTED"
                                    ));
                        }
                    }

                    // =================================================
                    // LOGIN SUCCESS
                    // =================================================

                    return ResponseEntity.ok(
                            Map.of(
                                    "id",
                                    user.getId(),

                                    "name",
                                    user.getName(),

                                    "email",
                                    user.getEmail(),

                                    "phone",
                                    user.getPhone() == null
                                            ? ""
                                            : user.getPhone(),

                                    "role",
                                    user.getRole(),

                                    "ownerId",
                                    user.getOwnerId() == null
                                            ? ""
                                            : user.getOwnerId(),

                                    "status",
                                    status
                            )
                    );
                })

                .orElseGet(() ->
                        ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of(
                                        "message",
                                        "Invalid email or password."
                                ))
                );
    }
}