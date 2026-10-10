package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
