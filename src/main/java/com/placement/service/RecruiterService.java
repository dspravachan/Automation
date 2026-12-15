package com.placement.service;

import com.placement.dto.JobForm;
import com.placement.dto.RecruiterRegistrationRequest;
import com.placement.entity.Job;
import com.placement.entity.RecruiterProfile;
import com.placement.entity.Role;
import com.placement.entity.User;
import com.placement.repository.JobRepository;
import com.placement.repository.RecruiterProfileRepository;
import com.placement.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class RecruiterService {

    private final UserRepository userRepository;
    private final RecruiterProfileRepository profileRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    public RecruiterService(
            UserRepository userRepository,
            RecruiterProfileRepository profileRepository,
            JobRepository jobRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.jobRepository = jobRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerRecruiter(RecruiterRegistrationRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.RECRUITER);

        userRepository.save(user);

        RecruiterProfile profile = new RecruiterProfile();
        profile.setUser(user);
        profile.setCompanyName(request.getCompanyName().trim());
        profile.setIndustry(request.getIndustry().trim());
        profile.setCompanyWebsite(
                request.getCompanyWebsite() == null
                        ? ""
                        : request.getCompanyWebsite().trim()
        );
        profile.setContactPhone(
                request.getContactPhone() == null
                        ? ""
                        : request.getContactPhone().trim()
        );

        profileRepository.save(profile);
    }

    private User findRecruiter(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter account not found.")
                );

        if (user.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "This account does not have recruiter access."
            );
        }

        return user;
    }

    @Transactional(readOnly = true)
    public String getCompanyName(String email) {

        User user = findRecruiter(email);

        return profileRepository.findByUser_Id(user.getId())
                .map(RecruiterProfile::getCompanyName)
                .orElse("Company");
    }

    @Transactional(readOnly = true)
    public List<Job> getRecruiterJobs(String email) {

        User user = findRecruiter(email);

        return jobRepository.findByRecruiter_IdOrderByCreatedAtDesc(
                user.getId()
        );
    }

    @Transactional(readOnly = true)
    public long countRecruiterJobs(String email) {

        User user = findRecruiter(email);

        return jobRepository.countByRecruiter_Id(user.getId());
    }

    @Transactional
    public void createJob(String email, JobForm form) {

        User recruiter = findRecruiter(email);

        RecruiterProfile profile = profileRepository
                .findByUser_Id(recruiter.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Complete your recruiter profile first."
                        )
                );

        Job job = new Job();
        job.setRecruiter(recruiter);
        job.setCompanyName(profile.getCompanyName());
        job.setTitle(form.getTitle().trim());
        job.setLocation(form.getLocation().trim());
        job.setEmploymentType(form.getEmploymentType());
        job.setDescription(form.getDescription().trim());
        job.setRequirements(
                form.getRequirements() == null
                        ? ""
                        : form.getRequirements().trim()
        );
        job.setSalaryRange(
                form.getSalaryRange() == null
                        ? ""
                        : form.getSalaryRange().trim()
        );
        job.setApplicationDeadline(form.getApplicationDeadline());
        job.setActive(true);

        jobRepository.save(job);
    }
}