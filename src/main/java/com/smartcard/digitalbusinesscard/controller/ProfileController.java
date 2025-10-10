package com.smartcard.digitalbusinesscard.controller;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.service.AnalyticsService;
import com.smartcard.digitalbusinesscard.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Controller for public profile viewing
 */
@Controller
public class ProfileController {

    private final ProfileService profileService;
    private final AnalyticsService analyticsService;

    // Manual constructor injection (replaces @RequiredArgsConstructor)
    public ProfileController(ProfileService profileService, AnalyticsService analyticsService) {
        this.profileService = profileService;
        this.analyticsService = analyticsService;
    }

    /**
     * Display public profile view
     */
    @GetMapping("/profile/{id}")
    public String viewProfile(@PathVariable Long id,
            @RequestParam(required = false) String context,
            HttpServletRequest request,
            Model model) {

        Optional<Profile> profileOpt = profileService.getProfileById(id);

        if (profileOpt.isEmpty()) {
            System.err.println("Profile not found with ID: " + id);
            model.addAttribute("error", "Profile not found");
            return "error";
        }

        Profile profile = profileOpt.get();

        System.out.println("Found profile: " + profile.getName() + " (ID: " + profile.getId() + ")");

        // Log the scan
        String deviceInfo = request.getHeader("User-Agent");
        String ipAddress = getClientIpAddress(request);
        String location = "Unknown"; // Could be enhanced with IP geolocation

        analyticsService.logScan(profile, deviceInfo, ipAddress, location, context);

        // Get contextual bio
        String contextualBio = profileService.getContextualBio(profile, context);

        model.addAttribute("profile", profile);
        model.addAttribute("contextualBio", contextualBio);
        model.addAttribute("context", context);

        return "profile";
    }

    /**
     * Extract client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
