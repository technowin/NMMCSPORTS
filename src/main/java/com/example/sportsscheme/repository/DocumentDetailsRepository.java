package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.DocumentDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentDetailsRepository extends JpaRepository<DocumentDetails, Integer> {
    List<DocumentDetails> findByDocId(Integer docId);   // note: changed below if FK field renamed
}