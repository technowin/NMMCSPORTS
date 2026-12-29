package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.DocumentDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentDetailsRepository extends JpaRepository<DocumentDetails, Integer> {

    // Since DocumentDetails now has a @ManyToOne DocumentMaster documentMaster,
    // query by nested property "documentMaster.id"
    List<DocumentDetails> findByDocumentMaster_Id(Integer docId);

    // Optional: get all documents uploaded by a specific user
    List<DocumentDetails> findByUser_Id(Integer userId);

    List<DocumentDetails> findByApplication_Id(Integer applicationId);    

    Optional<DocumentDetails> findFirstByUser_IdAndDocumentMaster_DocName(
            Integer userId, String docName);
}