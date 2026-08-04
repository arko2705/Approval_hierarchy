package com.example.approvalhierarchy.repository;

import com.example.approvalhierarchy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);

    // ISPM: Find orphan user accounts (users not linked to any employee)
    List<User> findByEmployeeIsNull();
}