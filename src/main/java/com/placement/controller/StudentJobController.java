package com.placement.controller;

import com.placement.entity.Application;
import com.placement.service.JobApplicationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentJobController {

    private final JobApplicationService jobApplicationService;

    public StudentJobController(
            JobApplicationService jobApplicationService) {

        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping("/student/jobs")
    public String browseJobs(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        String email = userDetails.getUsername();

        model.addAttribute(
                "jobs",
                jobApplicationService.getAvailableJobs()
        );

        model.addAttribute(
                "appliedJobIds",
                jobApplicationService.getAppliedJobIds(email)
        );

        return "student-jobs";
    }

    @PostMapping("/student/jobs/{jobId}/apply")
    public String applyForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            jobApplicationService.applyToJob(
                    userDetails.getUsername(),
                    jobId
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your job application was submitted successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/student/jobs";
    }

    @GetMapping("/student/applications")
    public String myApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        model.addAttribute(
                "applications",
                jobApplicationService.getMyApplications(
                        userDetails.getUsername()
                )
        );

        return "student-applications";
    }
}