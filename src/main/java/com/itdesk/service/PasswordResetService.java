package com.itdesk.service;

import com.itdesk.model.PasswordResetToken;
import com.itdesk.repository.PasswordResetTokenRepository;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserAccountRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final ResendEmailService emailService;

    public PasswordResetService(
            UserAccountRepository users,
            PasswordResetTokenRepository tokens,
            PasswordEncoder encoder,
            ResendEmailService emailService) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
        this.emailService = emailService;
    }

    public void sendResetLink(String email, String baseUrl) {
        users.findAll().stream()
                .filter(u -> u.isActive() &&
                        u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst()
                .ifPresent(user -> {
                    tokens.deleteByUsername(user.getUsername());

                    String token = UUID.randomUUID().toString();

                    PasswordResetToken reset = new PasswordResetToken();
                    reset.setToken(token);
                    reset.setUsername(user.getUsername());
                    reset.setExpiresAt(LocalDateTime.now().plusMinutes(30));
                    tokens.save(reset);

                    String resetLink = baseUrl + "/reset-password?token=" + token;
                    String message = "Hello " + user.getFullName() + ",\n\n"
                            + "Use the link below to reset your IT Desk password:\n\n"
                            + resetLink + "\n\n"
                            + "This link expires in 30 minutes.\n\n"
                            + "If you did not request this, ignore this email.";

                    if (!emailService.send(user.getEmail(),
                            "IT Desk - Password Reset", message)) {
                        System.err.println("Password reset email could not be delivered for "
                                + user.getUsername());
                    }
                });
    }

    public boolean isValid(String token) {
        return tokens.findByToken(token)
                .map(t -> t.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    @Transactional
    public boolean resetPassword(String token, String password) {
        var reset = tokens.findByToken(token).orElse(null);

        if (reset == null ||
                !reset.getExpiresAt().isAfter(LocalDateTime.now())) {
            return false;
        }

        var user = users.findByUsernameIgnoreCase(reset.getUsername())
                .orElse(null);

        if (user == null || !user.isActive()) {
            return false;
        }

        user.setPasswordHash(encoder.encode(password));
        users.save(user);
        tokens.deleteByUsername(user.getUsername());

        return true;
    }
}
