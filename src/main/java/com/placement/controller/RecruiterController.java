package com.placement.controller;

import com.placement.dto.JobForm;
import com.placement.dto.RecruiterRegistrationRequest;
import com.placement.service.RecruiterService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @GetMapping("/recruiter/register")
    public String showRecruiterRegistration(Model model) {
        model.addAttribute(
                "recruiterForm",
                new RecruiterRegistrationRequest()
        );

        return "recruiter-register";
    }

    @PostMapping("/recruiter/register")
    public String registerRecruiter(
            @Valid @ModelAttribute("recruiterForm")
            RecruiterRegistrationRequest request,
            BindingResult result) {

        if (result.hasErrors()) {
            return "recruiter-register";
        }

        try {
            recruiterService.registerRecruiter(request);
        } catch (IllegalArgumentException exception) {
            result.rejectValue(
                    "email",
                    "duplicate",
                    exception.getMessage()
            );

            return "recruiter-register";
        }

        return "redirect:/login?recruiterRegistered";
    }

    @GetMapping("/recruiter/dashboard")
    public String recruiterDashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        String email = userDetails.getUsername();

        model.addAttribute(
                "companyName",
                recruiterService.getCompanyName(email)
        );

        model.addAttribute(
                "jobs",
                recruiterService.getRecruiterJobs(email)
        );

        model.addAttribute(
                "jobCount",
                recruiterService.countRecruiterJobs(email)
        );

        return "recruiter-dashboard";
    }

    @GetMapping("/recruiter/jobs/new")
    public String showJobForm(Model model) {

        model.addAttribute("jobForm", new JobForm());

        return "recruiter-job-form";
    }

    @PostMapping("/recruiter/jobs/new")
    public String createJob(
            @Valid @ModelAttribute("jobForm") JobForm form,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "recruiter-job-form";
        }

        try {
            recruiterService.createJob(
                    userDetails.getUsername(),
                    form
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Job opportunity published successfully."
            );

            return "redirect:/recruiter/dashboard";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("jobError", exception.getMessage());

            return "recruiter-job-form";
        }
    }
}