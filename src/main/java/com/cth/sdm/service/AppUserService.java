package com.cth.sdm.service;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppUserService {

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private AppConfigService configService;

    @Autowired
    private AuditTrailService auditTrailService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AppUser register(String username, String rawPassword, String fullName, String role, boolean isLdap) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setLdap(isLdap);
        user.setLocked(false);
        user.setFailedAttempts(0);
        user.setPasswordExpiryDate(LocalDateTime.now().plusDays(90)); // Expires in 90 days

        AppUser saved = userRepository.save(user);

        // SMS/Email Trigger Check
        boolean smsEnabled = configService.getBoolean("SMS_AUTH_ENABLED", false);
        boolean emailEnabled = configService.getBoolean("EMAIL_AUTH_ENABLED", false);
        String triggerLogs = "";
        if (smsEnabled) {
            triggerLogs += "[SMS Simulated to " + username + " (Status: Success)] ";
        }
        if (emailEnabled) {
            triggerLogs += "[Email Simulated to " + username + " (Status: Success)] ";
        }

        auditTrailService.log("SYSTEM", "USER_REGISTRATION", "Registered user " + username + " with role " + role + ". " + triggerLogs);
        return saved;
    }

    public boolean authenticate(String username, String password) {
        boolean isLdapEnabled = configService.getBoolean("LDAP_ENABLED", false);
        Optional<AppUser> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            // Check if LDAP login is simulation-enabled and should register a new LDAP user
            if (isLdapEnabled) {
                // LDAP Active Directory simulation: Auto-register authenticated user
                register(username, password, "LDAP " + username, "MAKER", true);
                return true;
            }
            return false;
        }

        AppUser user = userOpt.get();

        if (user.isLocked()) {
            auditTrailService.log(username, "LOGIN_FAILED", "Failed login attempt: User account is locked.");
            return false;
        }

        if (user.getPasswordExpiryDate().isBefore(LocalDateTime.now())) {
            auditTrailService.log(username, "LOGIN_FAILED", "Failed login attempt: Password has expired.");
            return false;
        }

        boolean passwordMatch;
        if (user.isLdap() || isLdapEnabled) {
            // Simulated LDAP LDAP active directory authentication always matches for demo purposes
            passwordMatch = true;
        } else {
            passwordMatch = passwordEncoder.matches(password, user.getPasswordHash());
        }

        if (passwordMatch) {
            user.setFailedAttempts(0);
            userRepository.save(user);
            auditTrailService.log(username, "LOGIN_SUCCESS", "Successfully logged in " + (user.isLdap() ? "(LDAP)" : "(Local)"));
            return true;
        } else {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);
            if (attempts >= 3) {
                user.setLocked(true);
                auditTrailService.log(username, "ACCOUNT_LOCKED", "Account locked due to 3 failed consecutive login attempts.");
            } else {
                auditTrailService.log(username, "LOGIN_FAILED", "Failed login attempt: Password mismatch. Failure count: " + attempts);
            }
            userRepository.save(user);
            return false;
        }
    }

    public void lockUser(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLocked(true);
            userRepository.save(u);
            auditTrailService.log("ADMIN", "USER_LOCK", "Locked user: " + username);
        });
    }

    public void unlockUser(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLocked(false);
            u.setFailedAttempts(0);
            userRepository.save(u);
            auditTrailService.log("ADMIN", "USER_UNLOCK", "Unlocked user: " + username);
        });
    }

    public void resetPassword(String username, String rawPassword) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setPasswordExpiryDate(LocalDateTime.now().plusDays(90));
            userRepository.save(u);
            auditTrailService.log("SYSTEM", "USER_PASSWORD_RESET", "Password reset for user: " + username);
        });
    }

    public List<AppUser> getAllUsers() {
        return userRepository.findAll();
    }
}
