package com.example.sportsscheme.repository;

import com.example.sportsscheme.entity.ApplicationForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, Integer> {
    Optional<ApplicationForm> findByUser_Id(Integer userId);

    List<ApplicationForm> findByStatusidOrderByIdDesc(Integer statusid);
    List<ApplicationForm> findAllByOrderByIdDesc();
    List<ApplicationForm> findByUser_IdOrderByIdDesc(Integer userId);
    List<ApplicationForm> findByFullNameIgnoreCaseOrderByIdDesc(String fullName);
    List<ApplicationForm> findByAadharOrderByIdDesc(String aadhar);
    List<ApplicationForm> findByUser_IdAndYear(Integer userId, String year);

    @Query("SELECT DISTINCT a.remark FROM ApplicationForm a WHERE a.remark IS NOT NULL AND a.remark <> '' ORDER BY a.remark")
    List<String> findDistinctRemarks();    
    Optional<ApplicationForm> findByIdAndUser_Id(Integer id, Integer userId);

    boolean existsByAccountNoAndUser_IdNot(String accountNo, Integer userId);

    List<ApplicationForm> findByStatusidInOrderByIdDesc(List<Integer> statusids);    

    @Query("select a.sportType, a.statusid, count(a) from ApplicationForm a " +
        "where (:year = '' or a.year = :year) " +
        "and coalesce(a.statusid, 0) <> 11 " +
        "group by a.sportType, a.statusid")
    List<Object[]> dashboardCounts(@Param("year") String year);    
}