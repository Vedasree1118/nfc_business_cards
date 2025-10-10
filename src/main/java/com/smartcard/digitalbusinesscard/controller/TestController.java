package com.smartcard.digitalbusinesscard.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.service.ProfileService;
import com.smartcard.digitalbusinesscard.service.UserService;

/**
 * Controller for testing purposes - remove in production
 */
@Controller
@RequestMapping("/test")
public class TestController {

    private final UserService userService;
    private final ProfileService profileService;

    public TestController(UserService userService, ProfileService profileService) {
        this.userService = userService;
        this.profileService = profileService;
    }

    /**
     * Create a test profile for current user
     */
    @GetMapping("/create-profile")
    public String createTestProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Profile profile = new Profile();
        profile.setUser(user);
        profile.setName(user.getUsername());
        profile.setEmail(user.getEmail());
        profile.setPhone("+1234567890");
        profile.setDesignation("Software Developer");
        profile.setAbout("This is a test profile");

        Profile savedProfile = profileService.saveProfile(profile);

        System.out.println("Test profile created with ID: " + savedProfile.getId() + " for user: " + user.getUsername());
        System.out.println("Access it at: /profile/" + savedProfile.getId());

        return "redirect:/profile/" + savedProfile.getId();
    }
}
