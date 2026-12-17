package com.itdesk.service;

import com.itdesk.model.UserAccount;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository repository;
    private final PasswordEncoder encoder;

    public UserAccountService(UserAccountRepository repository,
                              PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public List<UserAccount> getAll() {
        return repository.findAll();
    }

    public List<UserAccount> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }

        String term = keyword.toLowerCase();

        return repository.findAll().stream()
                .filter(u ->
                        u.getUsername().toLowerCase().contains(term) ||
                        u.getFullName().toLowerCase().contains(term) ||
                        u.getEmail().toLowerCase().contains(term) ||
                        u.getRole().toLowerCase().contains(term))
                .toList();
    }

    public UserAccount getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserAccount findByUsername(String username) {
        return repository.findByUsernameIgnoreCase(username)
                .orElse(null);
    }

    public UserAccount save(UserAccount account) {

        if (account.getId() == null) {
            account.setPasswordHash(encoder.encode(account.getPassword()));
        } else {
            UserAccount existing = getById(account.getId());

            existing.setUsername(account.getUsername());
            existing.setFullName(account.getFullName());
            existing.setEmail(account.getEmail());
            existing.setRole(account.getRole());
            existing.setActive(account.isActive());

            if (account.getPassword() != null &&
                    !account.getPassword().isBlank()) {
                existing.setPasswordHash(
                        encoder.encode(account.getPassword()));
            }

            account = existing;
        }

        return repository.save(account);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public boolean usernameExists(String username) {
        return repository.existsByUsernameIgnoreCase(username);
    }

    public boolean emailExists(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    public long countAll() {
        return repository.count();
    }

    public long countActive() {
        return repository.findAll().stream()
                .filter(UserAccount::isActive).count();
    }

    public long countInactive() {
        return repository.findAll().stream()
                .filter(u -> !u.isActive()).count();
    }
}
