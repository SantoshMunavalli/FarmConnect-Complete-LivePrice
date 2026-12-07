package com.farmconnect.controller;

import com.farmconnect.entity.Role;
import com.farmconnect.entity.User;
import com.farmconnect.service.CropService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private final CropService users;
    private final JdbcTemplate jdbc;

    public ProfileController(CropService users, JdbcTemplate jdbc) {
        this.users = users;
        this.jdbc = jdbc;
    }

    public record ProfileRequest(@Email @Size(max=180) String email,
                                 @Size(max=160) String location,
                                 @Size(max=255) String address) {}

    @GetMapping("/me")
    public Map<String, Object> get(Authentication authentication) {
        User user = users.user(authentication.getName());
        String table = profileTable(user.getRole());
        Map<String, Object> profile = jdbc.query(
            "SELECT email, location, address FROM " + table + " WHERE user_id = ?",
            rs -> {
                if (!rs.next()) return Map.of();
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("email", rs.getString("email"));
                row.put("location", rs.getString("location"));
                row.put("address", rs.getString("address"));
                return row;
            }, user.getId());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("fullName", user.getFullName());
        response.put("mobile", user.getMobile());
        response.put("role", user.getRole());
        response.put("email", profile.getOrDefault("email", ""));
        response.put("location", profile.getOrDefault("location", ""));
        response.put("address", profile.getOrDefault("address", ""));
        return response;
    }

    @PutMapping("/me")
    @Transactional
    public Map<String, Object> update(Authentication authentication, @Valid @RequestBody ProfileRequest request) {
        User user = users.user(authentication.getName());
        String table = profileTable(user.getRole());
        jdbc.update("INSERT INTO " + table + " (user_id, email, location, address) VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE email = VALUES(email), location = VALUES(location), address = VALUES(address)",
                    user.getId(), clean(request.email()), clean(request.location()), clean(request.address()));
        return get(authentication);
    }

    private String profileTable(Role role) {
        return role == Role.FARMER ? "farmer_profiles" : "buyer_profiles";
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
