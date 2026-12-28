package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ParameterMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParameterMasterRepository extends JpaRepository<ParameterMaster, Integer> {

    List<ParameterMaster> findByParameterNameAndIsActiveOrderByParameterIdAsc(
            String parameterName, Integer isActive);
}