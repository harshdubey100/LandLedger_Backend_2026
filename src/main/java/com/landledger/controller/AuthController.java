
package com.landledger.controller;

import com.landledger.config.JwtService;
import com.landledger.model.Person;
import com.landledger.model.UserAccount;
import com.landledger.repository.PersonRepository;
import com.landledger.repository.UserAccountRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccountRepository users;
    private final PersonRepository people;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(
            UserAccountRepository users,
            PersonRepository people,
            PasswordEncoder encoder,
            JwtService jwt) {

        this.users = users;
        this.people = people;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public record RegisterRequest(
            String email,
            String password,
            String fullName,
            String role,
            String phone,
            String address,
            String walletAddress
    ) {}

    public record LoginRequest(String email, String password) {}

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> register(@RequestBody RegisterRequest r) {

        // Validate required fields
        if (r == null ||
                r.email() == null || r.email().isBlank() ||
                r.password() == null || r.password().isBlank() ||
                r.fullName() == null || r.fullName().isBlank() ||
                r.role() == null || r.role().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("error",
                            "Email, password, full name and role are required")
            );
        }

        String email = r.email().trim().toLowerCase();
        String fullName = r.fullName().trim();
        String role = r.role().trim().toUpperCase();

        if (!role.equals("OWNER") && !role.equals("BUYER")) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "Public registration is only available for OWNER and BUYER accounts. Staff accounts must be provisioned by an administrator.")
            );
        }

        if (r.password().length() < 8) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Password must contain at least 8 characters")
            );
        }

        if (users.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("error", "Email already registered")
            );
        }

        String ownerId = "P-" + java.util.UUID.randomUUID();
        String userId = "U-" + java.util.UUID.randomUUID();

        // Create Person
        Person person = new Person();
        person.setOwnerId(ownerId);
        person.setFullName(fullName);
        // No Aadhaar/KYC evidence is collected by this prototype registration form.
        // Keep the reference hash empty instead of fabricating a verification value.
        person.setAadhaarRefHash(null);
        person.setPhone(r.phone());
        person.setAddress(r.address());
        person.setKycStatus("PENDING");

        // Only OWNER and BUYER receive an owner/person association
        if (role.equals("OWNER") || role.equals("BUYER")) {
            people.save(person);
        }

        // Create UserAccount
        UserAccount user = new UserAccount();
        user.setUserId(userId);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(r.password()));
        user.setRole(role);
        user.setOwnerId(
                role.equals("OWNER") || role.equals("BUYER")
                        ? ownerId : null
        );
        user.setWalletAddress(r.walletAddress());

        users.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "token", jwt.makeToken(
                                userId,
                                role,
                                user.getOwnerId()
                        ),
                        "user", Map.of(
                                "userId", userId,
                                "email", email,
                                "role", role,
                                "ownerId",
                                user.getOwnerId() == null
                                        ? "" : user.getOwnerId()
                        )
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest r) {

        if (r == null ||
                r.email() == null || r.email().isBlank() ||
                r.password() == null || r.password().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "Email and password are required")
            );
        }

        String email = r.email().trim().toLowerCase();

        return users.findByEmail(email)
                .filter(u -> encoder.matches(
                        r.password(),
                        u.getPasswordHash()
                ))
                .<ResponseEntity<?>>map(u ->
                        ResponseEntity.ok(
                                Map.of(
                                        "token", jwt.makeToken(
                                                u.getUserId(),
                                                u.getRole(),
                                                u.getOwnerId()
                                        ),
                                        "user", Map.of(
                                                "userId", u.getUserId(),
                                                "email", u.getEmail(),
                                                "role", u.getRole(),
                                                "ownerId",
                                                u.getOwnerId() == null
                                                        ? "" : u.getOwnerId()
                                        )
                                )
                        )
                )
                .orElse(
                        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                                Map.of("error", "Wrong email or password")
                        )
                );
    }
}
