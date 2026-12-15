package com.placement.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        boolean admin = userDetails.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (admin) {
            return "redirect:/admin/dashboard";
        }

        boolean recruiter = userDetails.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_RECRUITER")
                );

        if (recruiter) {
            return "redirect:/recruiter/dashboard";
        }

        model.addAttribute("email", userDetails.getUsername());

        return "dashboard";
    }
}