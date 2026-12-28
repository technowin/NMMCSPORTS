package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ApplicationForm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, Integer> {
    Optional<ApplicationForm> findByUser_Id(Integer userId);

    List<ApplicationForm> findByStatusidOrderByIdDesc(Integer statusid);
    List<ApplicationForm> findAllByOrderByIdDesc();
    List<ApplicationForm> findByUser_IdOrderByIdDesc(Integer userId);
}