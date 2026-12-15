package com.placement.repository;

import com.placement.entity.Job;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByRecruiter_IdOrderByCreatedAtDesc(Long recruiterId);

    long countByRecruiter_Id(Long recruiterId);

    List<Job> findByActiveTrueAndApplicationDeadlineGreaterThanEqualOrderByCreatedAtDesc(
            LocalDate today
    );

    List<Job> findAllByOrderByCreatedAtDesc();
}