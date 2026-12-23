package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {
}