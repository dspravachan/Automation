package com.placement.controller;

import com.placement.dto.RegistrationRequest;
import com.placement.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registration", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(
            @Valid @ModelAttribute("registration")
            RegistrationRequest request,
            BindingResult result) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            authService.registerStudent(request);
        } catch (IllegalArgumentException exception) {
            result.rejectValue(
                    "email",
                    "duplicate",
                    exception.getMessage()
            );
            return "register";
        }

        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}