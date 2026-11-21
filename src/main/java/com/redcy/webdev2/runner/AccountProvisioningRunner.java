package com.redcy.webdev2.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.model.ClinicAccount;
import com.redcy.webdev2.repository.ClinicAccountRepository;

/**
 * Provisions local clinic accounts strictly from environment variables.
 * Never logs raw passwords or BCrypt hashes, and creates no default hardcoded credentials
 * when environment variables are omitted.
 */
@Component
@Order(3)
public class AccountProvisioningRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AccountProvisioningRunner.class);

    private final ClinicAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    private final String managerUsername;
    private final String managerPassword;
    private final String readerUsername;
    private final String readerPassword;

    public AccountProvisioningRunner(
            ClinicAccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.seed.manager-username:}") String managerUsername,
            @Value("${app.security.seed.manager-password:}") String managerPassword,
            @Value("${app.security.seed.reader-username:}") String readerUsername,
            @Value("${app.security.seed.reader-password:}") String readerPassword) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.managerUsername = managerUsername;
        this.managerPassword = managerPassword;
        this.readerUsername = readerUsername;
        this.readerPassword = readerPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        provisionIfConfigured(managerUsername, managerPassword, "Dr. Elena Cruz (Clinic Manager)", "CLINIC_MANAGER");
        provisionIfConfigured(readerUsername, readerPassword, "Marco Reyes (Clinic Assistant)", "STAFF_READER");
    }

    private void provisionIfConfigured(String username, String rawPassword, String fullName, String role) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            return;
        }

        String normalized = username.trim();
        String encoded = passwordEncoder.encode(rawPassword);

        ClinicAccount account = accountRepository.findByUsernameIgnoreCase(normalized)
                .map(existing -> {
                    existing.setPasswordHash(encoded);
                    existing.setFullName(fullName);
                    existing.setRole(role);
                    existing.setEnabled(true);
                    return existing;
                })
                .orElseGet(() -> new ClinicAccount(normalized, encoded, fullName, role));

        accountRepository.save(account);
        log.info("Provisioned clinic account '{}' with role {} (password stored as BCrypt hash).", normalized, role);
    }
}
