package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Owner;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
