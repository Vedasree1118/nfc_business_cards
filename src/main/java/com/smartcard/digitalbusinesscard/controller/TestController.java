package com.smartcard.digitalbusinesscard.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.service.ProfileService;
import com.smartcard.digitalbusinesscard.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Controller for testing purposes - remove in production
 */
@Controller
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final UserService userService;
    private final ProfileService profileService;

    /**
     * Create a test profile for current user
     */
    @GetMapping("/create-profile")
    public String createTestProfile(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if user already has a profile
        if (!profileService.getProfilesByUser(user).isEmpty()) {
            return "redirect:/dashboard";
        }

        // Create a test profile
        Profile profile = new Profile();
        profile.setUser(user);
        profile.setName(user.getUsername() + " Test Profile");
        profile.setEmail(user.getEmail());
        profile.setPhone("+1 (555) 123-4567");
        profile.setDesignation("Software Developer");
        profile.setAbout("This is a test profile created automatically for " + user.getUsername());
        profile.setSkills("Java, Spring Boot, Web Development");
        profile.setLinkedin("https://linkedin.com/in/" + user.getUsername());
        profile.setGithub("https://github.com/" + user.getUsername());
        profile.setPortfolio("https://" + user.getUsername() + ".dev");
        profile.setRecruiterBio("Looking for exciting opportunities in software development.");
        profile.setClientBio("Available for freelance projects and consulting.");
        profile.setProfessorBio("Interested in academic research and collaboration.");

        profileService.saveProfile(profile);

        return "redirect:/dashboard";
    }
}
