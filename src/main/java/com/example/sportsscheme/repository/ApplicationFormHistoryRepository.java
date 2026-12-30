package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ApplicationFormHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationFormHistoryRepository
        extends JpaRepository<ApplicationFormHistory, Integer> {

    List<ApplicationFormHistory> findByApplicationFormIdOrderByActionDateDesc(
            Integer applicationFormId
    );
}