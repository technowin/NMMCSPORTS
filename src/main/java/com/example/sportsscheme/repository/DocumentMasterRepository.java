package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.DocumentMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentMasterRepository extends JpaRepository<DocumentMaster, Integer> {
    Optional<DocumentMaster> findByDocName(String docName);
}