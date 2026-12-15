package com.placement.service;

import com.placement.entity.Application;
import com.placement.entity.ApplicationStatus;
import com.placement.entity.Role;
import com.placement.entity.User;

import com.placement.repository.ApplicationRepository;
import com.placement.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecruiterApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public RecruiterApplicationService(
            ApplicationRepository applicationRepository,
            UserRepository userRepository) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    private User findRecruiter(String email) {

        User recruiter = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter account not found.")
                );

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can manage job applications."
            );
        }

        return recruiter;
    }

    @Transactional(readOnly = true)
    public List<Application> getRecruiterApplications(String email) {

        User recruiter = findRecruiter(email);

        return applicationRepository.findAllForRecruiter(recruiter.getId());
    }

    @Transactional
    public void updateApplicationStatus(
            String email,
            Long applicationId,
            ApplicationStatus newStatus) {

        User recruiter = findRecruiter(email);

        if (newStatus == null || newStatus == ApplicationStatus.SUBMITTED) {
            throw new IllegalArgumentException(
                    "Select a valid new application status."
            );
        }

        Application application = applicationRepository
                .findForRecruiterById(applicationId, recruiter.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found or not owned by your company."
                        )
                );

        application.setStatus(newStatus);

        applicationRepository.save(application);
    }
}