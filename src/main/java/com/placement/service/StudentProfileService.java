package com.placement.service;

import com.placement.dto.StudentProfileForm;
import com.placement.entity.StudentProfile;
import com.placement.entity.User;
import com.placement.repository.StudentProfileRepository;
import com.placement.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Service
public class StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ResumeStorageService resumeStorageService;

    public StudentProfileService(
            StudentProfileRepository profileRepository,
            UserRepository userRepository,
            ResumeStorageService resumeStorageService) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.resumeStorageService = resumeStorageService;
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student account not found.")
                );
    }

    @Transactional(readOnly = true)
    public StudentProfile getProfile(String email) {

        User user = findUser(email);

        return profileRepository
                .findByStudentUserId(user.getId())
                .orElseGet(() -> {
                    StudentProfile profile = new StudentProfile();
                    profile.setUser(user);
                    return profile;
                });
    }

    @Transactional
    public void saveProfile(
            String email,
            StudentProfileForm form,
            MultipartFile resume) {

        User user = findUser(email);

        StudentProfile profile = profileRepository
                .findByStudentUserId(user.getId())
                .orElseGet(() -> {
                    StudentProfile newProfile = new StudentProfile();
                    newProfile.setUser(user);
                    return newProfile;
                });

        profile.setRegisterNumber(form.getRegisterNumber().trim());
        profile.setDepartment(form.getDepartment().trim());
        profile.setSemester(form.getSemester().trim());
        profile.setCgpa(form.getCgpa());
        profile.setSkills(
                form.getSkills() == null ? "" : form.getSkills().trim()
        );

        String oldResume = profile.getResumeFileName();

        if (resume != null && !resume.isEmpty()) {

            String storedName = resumeStorageService.store(resume);

            String originalName = StringUtils.cleanPath(
                    Objects.requireNonNullElse(
                            resume.getOriginalFilename(),
                            "resume.pdf"
                    )
            );

            int lastSlash = originalName.lastIndexOf('/');
            originalName = originalName.substring(lastSlash + 1);

            profile.setResumeFileName(storedName);
            profile.setResumeOriginalName(originalName);
        }

        profileRepository.save(profile);

        if (resume != null && !resume.isEmpty()
                && oldResume != null
                && !oldResume.equals(profile.getResumeFileName())) {
            resumeStorageService.delete(oldResume);
        }
    }
}