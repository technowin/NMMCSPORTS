package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ApplicationForm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, Integer> {
    Optional<ApplicationForm> findByUser_Id(Integer userId);
}