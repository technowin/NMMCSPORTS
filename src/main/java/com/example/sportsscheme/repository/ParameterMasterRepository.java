package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ParameterMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParameterMasterRepository extends JpaRepository<ParameterMaster, Integer> {

    List<ParameterMaster> findByParameterNameAndIsActiveOrderByParameterIdAsc(
            String parameterName, Integer isActive);

    @Query("select p.parameterValue from ParameterMaster p " +
        "where p.parameterName = :name and p.isActive = 1 order by p.parameterId")
    List<String> findActiveValues(@Param("name") String name);

}