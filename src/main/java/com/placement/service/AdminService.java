package com.placement.service;

import com.placement.entity.Application;
import com.placement.entity.ApplicationStatus;
import com.placement.entity.Job;
import com.placement.entity.Role;
import com.placement.entity.User;

import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobRepository;
import com.placement.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminService(
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public long countStudents() {
        return userRepository.countByRole(Role.STUDENT);
    }

    public long countRecruiters() {
        return userRepository.countByRole(Role.RECRUITER);
    }

    public long countJobs() {
        return jobRepository.count();
    }

    public long countApplications() {
        return applicationRepository.count();
    }

    public List<User> getStudents() {
        return userRepository.findByRoleOrderByIdDesc(Role.STUDENT);
    }

    public List<User> getRecruiters() {
        return userRepository.findByRoleOrderByIdDesc(Role.RECRUITER);
    }

    public List<Job> getJobs() {
        return jobRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Application> getApplications() {
        return applicationRepository.findAllForAdmin();
    }

    @Transactional
    public void toggleJobStatus(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Job not found.")
                );

        job.setActive(!job.isActive());
        jobRepository.save(job);
    }

    @Transactional
    public void updateApplicationStatus(
            Long applicationId,
            ApplicationStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Please select a valid application status."
            );
        }

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Application not found.")
                );

        application.setStatus(status);
        applicationRepository.save(application);
    }
}