package com.smartcard.digitalbusinesscard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcard.digitalbusinesscard.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Controller for authentication-related operations
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * Show login page
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Show registration page
     */
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    /**
     * Handle user registration
     */
    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        // Validation
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            return "register";
        }

        if (userService.existsByUsername(username)) {
            model.addAttribute("error", "Username already exists");
            return "register";
        }

        if (userService.existsByEmail(email)) {
            model.addAttribute("error", "Email already exists");
            return "register";
        }

        try {
            userService.createUser(username, email, password);
            model.addAttribute("success", "Registration successful! Please login to create your profile.");
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed. Please try again.");
            return "register";
        }
    }

    /**
     * Home page redirect
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
