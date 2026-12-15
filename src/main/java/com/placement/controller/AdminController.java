package com.placement.controller;

import com.placement.entity.ApplicationStatus;
import com.placement.service.AdminService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping({"/admin", "/admin/dashboard"})
    public String dashboard(Model model) {

        model.addAttribute("studentCount", adminService.countStudents());
        model.addAttribute("recruiterCount", adminService.countRecruiters());
        model.addAttribute("jobCount", adminService.countJobs());
        model.addAttribute("applicationCount", adminService.countApplications());

        model.addAttribute("students", adminService.getStudents());
        model.addAttribute("recruiters", adminService.getRecruiters());
        model.addAttribute("jobs", adminService.getJobs());
        model.addAttribute("applications", adminService.getApplications());

        model.addAttribute(
                "availableStatuses",
                new ApplicationStatus[] {
                    ApplicationStatus.SUBMITTED,
                    ApplicationStatus.UNDER_REVIEW,
                    ApplicationStatus.SHORTLISTED,
                    ApplicationStatus.REJECTED,
                    ApplicationStatus.SELECTED
                }
        );

        return "admin-dashboard";
    }

    @PostMapping("/admin/jobs/{jobId}/toggle")
    public String toggleJob(
            @PathVariable Long jobId,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.toggleJobStatus(jobId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Job status changed successfully."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/applications/{applicationId}/status")
    public String updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.updateApplicationStatus(applicationId, status);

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

        return "redirect:/admin/dashboard";
    }
}