package com.placement.repository;

import com.placement.entity.StudentProfile;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, Long> {

    @Query("SELECT p FROM StudentProfile p WHERE p.user.id = :userId")
    Optional<StudentProfile> findByStudentUserId(
            @Param("userId") Long userId
    );
}