package com.session17_bai5.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/profile/{username}")
    @PreAuthorize("isAuthenticated() and (#username == authentication.name or hasRole('ADMIN'))")
    public ResponseEntity<Map<String, Object>> getUserProfile(
            @PathVariable String username) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("username", username);
        profile.put("displayName", "Player " + username);
        profile.put("level", 25);
        profile.put("totalGamesPlayed", 150);
        profile.put("totalScore", 450000);
        return ResponseEntity.ok(profile);
    }

    @Secured("ROLE_ADMIN")
    @GetMapping("/admin/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> users = List.of(
                Map.of("id", 1, "username", "player1", "role", "PLAYER", "status", "ACTIVE"),
                Map.of("id", 2, "username", "moderator1", "role", "GAME_MODERATOR", "status", "ACTIVE"),
                Map.of("id", 3, "username", "admin1", "role", "ADMIN", "status", "ACTIVE")
        );
        return ResponseEntity.ok(users);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/admin/users/{userId}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("status", "DELETED");
        response.put("message", "User account deleted successfully by admin");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", 15000);
        stats.put("totalGames", 50);
        stats.put("activeSessionsToday", 3200);
        stats.put("totalRevenue", 125000);
        stats.put("totalComments", 89000);
        stats.put("reportedComments", 45);
        return ResponseEntity.ok(stats);
    }

    @PutMapping("/profile/{username}/update")
    @PreAuthorize("isAuthenticated() and #username == authentication.name")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @PathVariable String username,
            @RequestBody Map<String, Object> profileData) {
        Map<String, Object> response = new HashMap<>();
        response.put("username", username);
        response.put("updatedData", profileData);
        response.put("status", "UPDATED");
        response.put("message", "Profile updated successfully");
        return ResponseEntity.ok(response);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/admin/users/{userId}/role")
    public ResponseEntity<Map<String, Object>> changeUserRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> roleData) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("newRole", roleData.get("role"));
        response.put("status", "ROLE_CHANGED");
        response.put("message", "User role updated successfully by admin");
        return ResponseEntity.ok(response);
    }
}
