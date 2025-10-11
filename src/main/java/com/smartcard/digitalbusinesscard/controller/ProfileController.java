package com.smartcard.digitalbusinesscard.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.service.AnalyticsService;
import com.smartcard.digitalbusinesscard.service.ProfileModeService;
import com.smartcard.digitalbusinesscard.service.ProfileService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controller for public profile viewing
 */
@Controller
public class ProfileController {

    private final ProfileService profileService;
    private final AnalyticsService analyticsService;
    private final ProfileModeService profileModeService;

    public ProfileController(ProfileService profileService,
            AnalyticsService analyticsService,
            ProfileModeService profileModeService) {
        this.profileService = profileService;
        this.analyticsService = analyticsService;
        this.profileModeService = profileModeService;
    }

    /**
     * View public profile - ONE URL, dynamic content based on profile's default
     * mode
     */
    @GetMapping("/profile/{id}")
    public String viewProfile(@PathVariable Long id,
            @RequestParam(required = false) String context,
            HttpServletRequest request,
            Model model) {

        Optional<Profile> profileOpt = profileService.getProfileById(id);

        if (profileOpt.isEmpty()) {
            model.addAttribute("error", "Profile not found");
            return "error";
        }

        Profile profile = profileOpt.get();

        // Determine active context:
        // 1. If URL has ?context=xxx, use that (manual override)
        // 2. Otherwise, use the DEFAULT MODE from database
        String activeContext;
        if (context != null && !context.isEmpty()) {
            activeContext = context;
        } else {
            activeContext = profileModeService.getProfileMode(id); // ✅ FROM DATABASE
        }

        // Get the appropriate bio based on context
        String displayBio = getContextualBio(profile, activeContext);

        // Log the scan
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = getClientIp(request);

        analyticsService.logScan(
                profile,
                userAgent != null ? userAgent : "Unknown",
                ipAddress,
                null,
                activeContext
        );

        // Add attributes to model
        model.addAttribute("profile", profile);
        model.addAttribute("context", activeContext);
        model.addAttribute("displayBio", displayBio);
        model.addAttribute("availableContexts", getAvailableContexts(profile));

        return "profile";
    }

    /**
     * Get contextual bio based on selected mode
     */
    private String getContextualBio(Profile profile, String context) {
        return switch (context.toLowerCase()) {
            case "recruiter", "recruiting", "job" ->
                profile.getRecruiterBio() != null && !profile.getRecruiterBio().isEmpty()
                ? profile.getRecruiterBio()
                : profile.getAbout();
            case "client", "business", "corporate" ->
                profile.getClientBio() != null && !profile.getClientBio().isEmpty()
                ? profile.getClientBio()
                : profile.getAbout();
            case "professor", "academic", "research" ->
                profile.getProfessorBio() != null && !profile.getProfessorBio().isEmpty()
                ? profile.getProfessorBio()
                : profile.getAbout();
            default ->
                profile.getAbout();
        };
    }

    /**
     * Get list of available contexts for this profile
     */
    private java.util.List<String> getAvailableContexts(Profile profile) {
        java.util.List<String> contexts = new java.util.ArrayList<>();
        contexts.add("general");

        if (profile.getRecruiterBio() != null && !profile.getRecruiterBio().isEmpty()) {
            contexts.add("recruiter");
        }
        if (profile.getClientBio() != null && !profile.getClientBio().isEmpty()) {
            contexts.add("client");
        }
        if (profile.getProfessorBio() != null && !profile.getProfessorBio().isEmpty()) {
            contexts.add("professor");
        }

        return contexts;
    }

    /**
     * Get client IP address
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
