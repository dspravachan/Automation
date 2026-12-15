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

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobApplicationService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public JobApplicationService(
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            UserRepository userRepository) {

        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    private User findStudent(String email) {

        User student = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student account not found.")
                );

        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException(
                    "Only students can apply for jobs."
            );
        }

        return student;
    }

    @Transactional(readOnly = true)
    public List<Job> getAvailableJobs() {

        return jobRepository
                .findByActiveTrueAndApplicationDeadlineGreaterThanEqualOrderByCreatedAtDesc(
                        LocalDate.now()
                );
    }

    @Transactional(readOnly = true)
    public Set<Long> getAppliedJobIds(String email) {

        User student = findStudent(email);

        return applicationRepository
                .findByStudent_IdOrderByAppliedAtDesc(student.getId())
                .stream()
                .map(application -> application.getJob().getId())
                .collect(Collectors.toSet());
    }

    @Transactional
    public void applyToJob(String email, Long jobId) {

        User student = findStudent(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job opportunity not found.")
                );

        if (!job.isActive()) {
            throw new IllegalArgumentException(
                    "This job opportunity is no longer active."
            );
        }

        if (job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "The application deadline has passed."
            );
        }

        if (applicationRepository.existsByStudent_IdAndJob_Id(
                student.getId(), job.getId())) {

            throw new IllegalArgumentException(
                    "You have already applied for this job."
            );
        }

        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.SUBMITTED);

        applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<Application> getMyApplications(String email) {

        User student = findStudent(email);

        return applicationRepository
                .findByStudent_IdOrderByAppliedAtDesc(student.getId());
    }
}