package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.PasswordStorage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordStorageRepository extends JpaRepository<PasswordStorage, Integer> {
}