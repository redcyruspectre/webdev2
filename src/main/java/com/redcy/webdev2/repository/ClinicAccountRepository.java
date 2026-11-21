package com.redcy.webdev2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.ClinicAccount;

public interface ClinicAccountRepository extends JpaRepository<ClinicAccount, Long> {

    Optional<ClinicAccount> findByUsernameIgnoreCase(String username);
}
