package com.redcy.webdev2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
