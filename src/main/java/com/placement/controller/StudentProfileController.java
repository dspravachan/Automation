package com.placement.controller;

import com.placement.dto.StudentProfileForm;
import com.placement.entity.StudentProfile;
import com.placement.service.ResumeStorageService;
import com.placement.service.StudentProfileService;

import jakarta.validation.Valid;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class StudentProfileController {

    private final StudentProfileService profileService;
    private final ResumeStorageService resumeStorageService;

    public StudentProfileController(
            StudentProfileService profileService,
            ResumeStorageService resumeStorageService) {

        this.profileService = profileService;
        this.resumeStorageService = resumeStorageService;
    }

    @GetMapping("/student/profile")
    public String showProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        StudentProfile profile =
                profileService.getProfile(userDetails.getUsername());

        model.addAttribute(
                "profileForm",
                StudentProfileForm.from(profile)
        );

        model.addAttribute(
                "currentResumeName",
                profile.getResumeOriginalName()
        );

        return "student-profile";
    }

    @PostMapping(
            value = "/student/profile",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public String saveProfile(
            @Valid @ModelAttribute("profileForm")
            StudentProfileForm form,
            BindingResult bindingResult,
            @RequestParam(value = "resume", required = false)
            MultipartFile resume,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            addCurrentResume(userDetails.getUsername(), model);
            return "student-profile";
        }

        try {
            profileService.saveProfile(
                    userDetails.getUsername(),
                    form,
                    resume
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your student profile has been saved successfully."
            );

            return "redirect:/student/profile";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("profileError", exception.getMessage());

            addCurrentResume(userDetails.getUsername(), model);

            return "student-profile";
        }
    }

    @GetMapping("/student/profile/resume")
    public ResponseEntity<Resource> downloadResume(
            @AuthenticationPrincipal UserDetails userDetails) {

        StudentProfile profile =
                profileService.getProfile(userDetails.getUsername());

        if (profile.getResumeFileName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No resume has been uploaded."
            );
        }

        Resource resource;

        try {
            resource = resumeStorageService.load(
                    profile.getResumeFileName()
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Resume not found."
            );
        }

        String filename = profile.getResumeOriginalName() == null
                ? "resume.pdf"
                : profile.getResumeOriginalName();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(filename, StandardCharsets.UTF_8)
                                .build()
                                .toString()
                )
                .body(resource);
    }

    private void addCurrentResume(String email, Model model) {

        StudentProfile currentProfile = profileService.getProfile(email);

        model.addAttribute(
                "currentResumeName",
                currentProfile.getResumeOriginalName()
        );
    }
}