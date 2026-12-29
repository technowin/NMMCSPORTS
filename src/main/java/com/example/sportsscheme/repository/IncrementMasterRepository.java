package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.IncrementMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IncrementMasterRepository extends JpaRepository<IncrementMaster, Integer> {

    Optional<IncrementMaster> findByIncrementFieldNameAndIsActive(String incrementFieldName, Integer isActive);
}