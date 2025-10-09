package com.smartcard.digitalbusinesscard.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.service.AnalyticsService;
import com.smartcard.digitalbusinesscard.service.ProfileService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * Controller for public profile viewing
 */
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final AnalyticsService analyticsService;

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
            return "error";
        }

        Profile profile = profileOpt.get();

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
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");
        if (xForwardedForHeader == null) {
            return request.getRemoteAddr();
        } else {
            return xForwardedForHeader.split(",")[0];
        }
    }
}
