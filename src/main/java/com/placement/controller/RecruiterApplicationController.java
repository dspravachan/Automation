package com.placement.controller;

import com.placement.entity.ApplicationStatus;
import com.placement.service.RecruiterApplicationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecruiterApplicationController {

    private final RecruiterApplicationService applicationService;

    public RecruiterApplicationController(
            RecruiterApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    @GetMapping("/recruiter/applications")
    public String viewApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        model.addAttribute(
                "applications",
                applicationService.getRecruiterApplications(
                        userDetails.getUsername()
                )
        );

        model.addAttribute(
                "availableStatuses",
                new ApplicationStatus[] {
                    ApplicationStatus.UNDER_REVIEW,
                    ApplicationStatus.SHORTLISTED,
                    ApplicationStatus.REJECTED,
                    ApplicationStatus.SELECTED
                }
        );

        return "recruiter-applications";
    }

    @PostMapping("/recruiter/applications/{applicationId}/status")
    public String updateStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            applicationService.updateApplicationStatus(
                    userDetails.getUsername(),
                    applicationId,
                    status
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Application status updated successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/recruiter/applications";
    }
}