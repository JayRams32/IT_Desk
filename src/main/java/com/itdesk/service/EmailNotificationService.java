package com.itdesk.service;

import com.itdesk.repository.UserAccountRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final UserAccountRepository userRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public EmailNotificationService(
            UserAccountRepository userRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.userRepository = userRepository;
        this.mailSenderProvider = mailSenderProvider;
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

            JavaMailSender sender = mailSenderProvider.getIfAvailable();

            if (sender == null) {
                System.out.println("Email notification skipped: SMTP is not configured.");
                return false;
            }

            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(account.getEmail());
            mail.setSubject(subject);
            mail.setText(message);

            sender.send(mail);

            System.out.println("Email notification sent to " + account.getEmail());
            return true;

        } catch (Exception exception) {
            System.err.println("Email notification failed: " + exception.getMessage());
            return false;
        }
    }
}
