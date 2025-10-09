package com.smartcard.digitalbusinesscard.controller;

import com.google.zxing.WriterException;
import com.lowagie.text.DocumentException;
import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.ScanLog;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.service.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for dashboard and profile management
 */
@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProfileService profileService;
    private final UserService userService;
    private final AnalyticsService analyticsService;
    private final QRService qrService;
    private final PDFService pdfService;

    /**
     * Dashboard home page
     */
    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);
        List<Profile> profiles = profileService.getProfilesByUser(user);

        model.addAttribute("profiles", profiles);
        model.addAttribute("user", user);

        return "dashboard";
    }

    /**
     * Show profile creation/edit form
     */
    @GetMapping("/profile/edit")
    public String editProfile(@RequestParam(required = false) Long id,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);
        Profile profile;

        if (id != null) {
            Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);
            if (profileOpt.isEmpty()) {
                return "redirect:/dashboard";
            }
            profile = profileOpt.get();
        } else {
            profile = new Profile();
            profile.setUser(user);
        }

        model.addAttribute("profile", profile);
        model.addAttribute("isEdit", id != null);

        return "profile-edit";
    }

    /**
     * Save profile
     */
    @PostMapping("/profile/save")
    public String saveProfile(@ModelAttribute Profile profile,
            Authentication authentication) {

        User user = getCurrentUser(authentication);
        profile.setUser(user);

        profileService.saveProfile(profile);

        return "redirect:/dashboard";
    }

    /**
     * Delete profile
     */
    @PostMapping("/profile/delete/{id}")
    public String deleteProfile(@PathVariable Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isPresent()) {
            profileService.deleteProfile(id);
        }

        return "redirect:/dashboard";
    }

    /**
     * Show analytics for a profile
     */
    @GetMapping("/analytics/{id}")
    public String analytics(@PathVariable Long id,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return "redirect:/dashboard";
        }

        Profile profile = profileOpt.get();
        long totalScans = analyticsService.getTotalScans(profile);
        List<ScanLog> recentScans = analyticsService.getRecentScans(profile);
        Map<String, Long> scansByContext = analyticsService.getScansByContext(profile);

        model.addAttribute("profile", profile);
        model.addAttribute("totalScans", totalScans);
        model.addAttribute("recentScans", recentScans);
        model.addAttribute("scansByContext", scansByContext);

        return "analytics";
    }

    /**
     * Generate and download QR code
     */
    @GetMapping("/qr/{id}")
    public ResponseEntity<byte[]> generateQR(@PathVariable Long id,
            @RequestParam(required = false) String context,
            Authentication authentication,
            HttpServletRequest request) {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            String profileUrl = qrService.generateProfileUrl(baseUrl, id, context);
            byte[] qrCode = qrService.generateQRCode(profileUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("attachment", "profile-" + id + "-qr.png");

            return ResponseEntity.ok().headers(headers).body(qrCode);

        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Generate and download PDF resume
     */
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> generatePDF(@PathVariable Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Profile profile = profileOpt.get();
            byte[] pdfBytes = pdfService.generateResumePDF(profile);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", profile.getName() + "-resume.pdf");

            return ResponseEntity.ok().headers(headers).body(pdfBytes);

        } catch (DocumentException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get current authenticated user
     */
    private User getCurrentUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
