package com.itdesk.config;

import com.itdesk.model.UserAccount;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserDataInitializer implements CommandLineRunner {

    private final UserAccountRepository repository;
    private final PasswordEncoder encoder;

    public UserDataInitializer(
            UserAccountRepository repository,
            PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        createAccountIfConfigured(
                "admin",
                "System Administrator",
                "admin@itdesk.local",
                "ITDESK_ADMIN_PASSWORD",
                "ADMIN"
        );

        createAccountIfConfigured(
                "technician",
                "IT Technician",
                System.getenv().getOrDefault(
                        "ITDESK_TECHNICIAN_EMAIL",
                        "technician@itdesk.local"
                ),
                "ITDESK_TECHNICIAN_PASSWORD",
                "TECHNICIAN"
        );
    }

    private void createAccountIfConfigured(
            String username,
            String fullName,
            String email,
            String passwordVariable,
            String role) {

        if (repository.existsByUsernameIgnoreCase(username)) {
            return;
        }

        String password = System.getenv(passwordVariable);

        if (password == null || password.isBlank()) {
            System.out.println(
                    "Initial account skipped: configure " + passwordVariable
            );
            return;
        }

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setFullName(fullName);
        account.setEmail(email);
        account.setPasswordHash(encoder.encode(password));
        account.setRole(role);
        account.setActive(true);

        repository.save(account);

        System.out.println("Initial " + role + " account created.");
    }
}
