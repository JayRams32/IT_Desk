package com.itdesk.service;

import com.itdesk.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final UserAccountRepository userRepository;
    private final ResendEmailService emailService;

    public EmailNotificationService(
            UserAccountRepository userRepository,
            ResendEmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public boolean notifyAccount(String username, String subject, String message) {
        try {
            if (username == null || username.isBlank()) {
                return false;
            }

            var account = userRepository.findByUsernameIgnoreCase(username.trim())
                    .filter(user -> user.isActive())
                    .orElse(null);

            if (account == null || account.getEmail() == null
                    || account.getEmail().isBlank()) {
                System.out.println("Email notification skipped: no active account or email for " + username);
                return false;
            }

            return emailService.send(account.getEmail(), subject, message);

        } catch (Exception exception) {
            System.err.println("Email notification failed: " + exception.getMessage());
            return false;
        }
    }
}
