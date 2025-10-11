package com.smartcard.digitalbusinesscard.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.google.zxing.WriterException;
import com.lowagie.text.DocumentException;
import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.ScanLog;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.service.AnalyticsService;
import com.smartcard.digitalbusinesscard.service.FileUploadService;
import com.smartcard.digitalbusinesscard.service.PDFService;
import com.smartcard.digitalbusinesscard.service.ProfileModeService;
import com.smartcard.digitalbusinesscard.service.ProfileService;
import com.smartcard.digitalbusinesscard.service.QRService;
import com.smartcard.digitalbusinesscard.service.UserService;
import com.smartcard.digitalbusinesscard.service.VCardService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controller for dashboard and profile management
 */
@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final ProfileService profileService;
    private final UserService userService;
    private final QRService qrService;
    private final VCardService vCardService;
    private final PDFService pdfService;
    private final AnalyticsService analyticsService;
    private final FileUploadService fileUploadService;
    private final ProfileModeService profileModeService;

    public DashboardController(ProfileService profileService, UserService userService,
            QRService qrService, VCardService vCardService,
            PDFService pdfService, AnalyticsService analyticsService,
            FileUploadService fileUploadService,
            ProfileModeService profileModeService) {
        this.profileService = profileService;
        this.userService = userService;
        this.qrService = qrService;
        this.vCardService = vCardService;
        this.pdfService = pdfService;
        this.analyticsService = analyticsService;
        this.fileUploadService = fileUploadService;
        this.profileModeService = profileModeService;
    }

    /**
     * Display dashboard home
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
     * Show form to create new profile
     */
    @GetMapping("/profile/new")
    public String newProfileForm(Model model) {
        model.addAttribute("profile", new Profile());
        model.addAttribute("isEdit", false);
        return "profile-edit";
    }

    /**
     * Show form to edit existing profile
     */
    @GetMapping("/profile/edit/{id}")
    public String editProfileForm(@PathVariable Long id, Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("profile", profileOpt.get());
        model.addAttribute("isEdit", true);
        return "profile-edit";
    }

    /**
     * Save profile (create or update)
     */
    @PostMapping("/profile/save")
    public String saveProfile(@ModelAttribute Profile profile,
            @RequestParam(required = false) MultipartFile profilePictureFile,
            @RequestParam(required = false) MultipartFile companyLogoFile,
            Authentication authentication,
            Model model) {
        try {
            User user = getCurrentUser(authentication);
            Profile profileToSave;

            // If editing existing profile
            if (profile.getId() != null) {
                Optional<Profile> existingOpt = profileService.getProfileByIdAndUser(profile.getId(), user);

                if (existingOpt.isEmpty()) {
                    model.addAttribute("error", "Profile not found or access denied");
                    model.addAttribute("profile", profile);
                    model.addAttribute("isEdit", true);
                    return "profile-edit";
                }

                // Get existing profile and update fields
                profileToSave = existingOpt.get();

                // Update all fields from form
                profileToSave.setName(profile.getName());
                profileToSave.setEmail(profile.getEmail());
                profileToSave.setPhone(profile.getPhone());
                profileToSave.setDesignation(profile.getDesignation());
                profileToSave.setAbout(profile.getAbout());
                profileToSave.setSkills(profile.getSkills());
                profileToSave.setLinkedin(profile.getLinkedin());
                profileToSave.setGithub(profile.getGithub());
                profileToSave.setPortfolio(profile.getPortfolio());
                profileToSave.setRecruiterBio(profile.getRecruiterBio());
                profileToSave.setClientBio(profile.getClientBio());
                profileToSave.setProfessorBio(profile.getProfessorBio());

                // User is already set, just update timestamp
                profileToSave.setUpdatedAt(LocalDateTime.now());

            } else {
                // New profile
                profileToSave = profile;
                profileToSave.setUser(user);
                profileToSave.setCreatedAt(LocalDateTime.now());
                profileToSave.setUpdatedAt(LocalDateTime.now());
            }

            // Handle file uploads
            if (profilePictureFile != null && !profilePictureFile.isEmpty()) {
                String picturePath = fileUploadService.saveProfilePicture(profilePictureFile);
                profileToSave.setProfilePicture(picturePath);
            }

            if (companyLogoFile != null && !companyLogoFile.isEmpty()) {
                String logoPath = fileUploadService.saveCompanyLogo(companyLogoFile);
                profileToSave.setCompanyLogo(logoPath);
            }

            // Save profile
            profileService.saveProfile(profileToSave);

            return "redirect:/dashboard";

        } catch (IOException e) {
            model.addAttribute("error", "Failed to upload file: " + e.getMessage());
            model.addAttribute("profile", profile);
            model.addAttribute("isEdit", profile.getId() != null);
            return "profile-edit";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to save profile: " + e.getMessage());
            model.addAttribute("profile", profile);
            model.addAttribute("isEdit", profile.getId() != null);
            return "profile-edit";
        }
    }

    /**
     * Delete profile
     */
    @PostMapping("/profile/delete/{id}")
    public String deleteProfile(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isPresent()) {
            profileService.deleteProfile(profileOpt.get());
        }

        return "redirect:/dashboard";
    }

    /**
     * Generate and download QR code (NO CONTEXT - uses database mode)
     */
    @GetMapping("/qr/{id}")
    public ResponseEntity<byte[]> generateQRCode(@PathVariable Long id,
            Authentication authentication,
            HttpServletRequest request) throws WriterException, IOException {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();

        // ✅ Generate URL WITHOUT context - profile page will read mode from database
        String profileUrl = qrService.generateProfileUrl(baseUrl, id, null);

        byte[] qrCodeBytes = qrService.generateQRCode(profileUrl);

        String filename = String.format("qr-code-%d.png", id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.IMAGE_PNG)
                .body(qrCodeBytes);
    }

    /**
     * Generate and download vCard
     */
    @GetMapping("/vcard/{id}")
    public ResponseEntity<String> generateVCard(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Profile profile = profileOpt.get();
        String vcard = vCardService.generateVCard(profile);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=contact-" + profile.getName().replaceAll(" ", "-") + ".vcf")
                .contentType(MediaType.TEXT_PLAIN)
                .body(vcard);
    }

    /**
     * Generate and download PDF resume
     */
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> generatePDF(@PathVariable Long id,
            Authentication authentication) throws DocumentException {

        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(id, user);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Profile profile = profileOpt.get();

        byte[] pdfBytes;
        try {
            pdfBytes = pdfService.generatePDF(profile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=resume-" + profile.getName().replaceAll(" ", "-") + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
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
     * Set profile mode for dynamic content display (SAVES TO DATABASE)
     */
    @PostMapping("/set-mode")
    @ResponseBody
    public ResponseEntity<Map<String, String>> setProfileMode(
            @RequestParam Long profileId,
            @RequestParam String mode,
            Authentication authentication) { // ✅ REMOVED HttpSession

        // Verify user owns this profile
        User user = getCurrentUser(authentication);
        Optional<Profile> profileOpt = profileService.getProfileByIdAndUser(profileId, user);

        if (profileOpt.isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Profile not found or access denied");
            return ResponseEntity.status(403).body(errorResponse);
        }

        // Save mode to database
        profileModeService.setProfileMode(profileId, mode);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("mode", mode);
        response.put("profileId", profileId.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Helper method to get current user
     */
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
