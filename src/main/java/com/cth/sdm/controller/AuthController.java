package com.cth.sdm.controller;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.service.AppUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AppUserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        boolean authenticated = userService.authenticate(username, password);
        if (authenticated) {
            // Find user details
            AppUser user = userService.getAllUsers().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username))
                    .findFirst()
                    .orElse(null);
            return ResponseEntity.ok(Map.of("success", true, "user", user));
        } else {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Authentication failed. Incorrect username/password or user is locked."));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            String fullName = request.get("fullName");
            String role = request.get("role"); // ADMIN, MAKER, CHECKER
            boolean isLdap = Boolean.parseBoolean(request.getOrDefault("isLdap", "false"));

            AppUser user = userService.register(username, password, fullName, role, isLdap);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<AppUser>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/users/lock")
    public ResponseEntity<?> lockUser(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        userService.lockUser(username);
        return ResponseEntity.ok(Map.of("message", "User locked successfully."));
    }

    @PostMapping("/users/unlock")
    public ResponseEntity<?> unlockUser(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        userService.unlockUser(username);
        return ResponseEntity.ok(Map.of("message", "User unlocked successfully."));
    }

    @PostMapping("/users/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        userService.resetPassword(username, password);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully."));
    }
}
