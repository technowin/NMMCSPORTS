package com.example.sportsscheme.service;

import com.example.sportsscheme.entity.IncrementMaster;
import com.example.sportsscheme.repository.IncrementMasterRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ApplicationNumberService {

    private final IncrementMasterRepository incrementRepo;

    @PersistenceContext
    private EntityManager em;

    public ApplicationNumberService(IncrementMasterRepository incrementRepo) {
        this.incrementRepo = incrementRepo;
    }

    /**
     * Generates next application number, increments the increment_master row.
     * Must be called inside a transactional context (from submit()).
     */
    @Transactional
    public String getNextApplicationNumber(String username) {
        IncrementMaster inc = incrementRepo
                .findByIncrementFieldNameAndIsActive("Application No", 1)
                .orElseGet(() -> {
                    IncrementMaster newInc = new IncrementMaster();
                    newInc.setIncrementFieldName("Application No");
                    newInc.setIncrementFieldNumber("0");
                    newInc.setIncrementFieldBy(1);
                    newInc.setIsActive(1);
                    newInc.setCreatedAt(LocalDateTime.now());
                    newInc.setCreatedBy(username);
                    newInc.setUpdatedAt(LocalDateTime.now());
                    newInc.setUpdatedBy(username);
                    return incrementRepo.save(newInc);
                });

        // Lock the row for update
        IncrementMaster locked = em.find(IncrementMaster.class, inc.getId());
        int current = 0;
        try {
            current = Integer.parseInt(locked.getIncrementFieldNumber() == null ? "0" : locked.getIncrementFieldNumber().trim());
        } catch (NumberFormatException e) {
            current = 0;
        }
        int by = locked.getIncrementFieldBy() == null ? 1 : locked.getIncrementFieldBy();
        int next = current + by;
        locked.setIncrementFieldNumber(String.valueOf(next));
        locked.setUpdatedAt(LocalDateTime.now());
        locked.setUpdatedBy(username);
        incrementRepo.save(locked);

        // Format 6 digits: 000001
        return String.format("%06d", next);
    }
}