package com.placement.repository;

import com.placement.entity.Application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    boolean existsByStudent_IdAndJob_Id(Long studentId, Long jobId);

    List<Application> findByStudent_IdOrderByAppliedAtDesc(Long studentId);

    @Query("""
        SELECT a FROM Application a
        JOIN FETCH a.student
        JOIN FETCH a.job j
        WHERE j.recruiter.id = :recruiterId
        ORDER BY a.appliedAt DESC
    """)
    List<Application> findAllForRecruiter(
            @Param("recruiterId") Long recruiterId
    );

    @Query("""
        SELECT a FROM Application a
        JOIN FETCH a.student
        JOIN FETCH a.job j
        WHERE a.id = :applicationId
        AND j.recruiter.id = :recruiterId
    """)
    Optional<Application> findForRecruiterById(
            @Param("applicationId") Long applicationId,
            @Param("recruiterId") Long recruiterId
    );

    @Query("""
        SELECT a FROM Application a
        JOIN FETCH a.student
        JOIN FETCH a.job j
        JOIN FETCH j.recruiter
        ORDER BY a.appliedAt DESC
    """)
    List<Application> findAllForAdmin();
}