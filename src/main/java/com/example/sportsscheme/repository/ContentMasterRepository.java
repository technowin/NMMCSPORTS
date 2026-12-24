package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ContentMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContentMasterRepository extends JpaRepository<ContentMaster, Integer> {
    List<ContentMaster> findByApplicableFor(String applicableFor);
}