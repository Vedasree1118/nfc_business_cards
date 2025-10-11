package com.smartcard.digitalbusinesscard.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.service.NFCService;
import com.smartcard.digitalbusinesscard.service.ProfileService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST API for NFC operations
 */
@RestController
@RequestMapping("/api/nfc")
public class NFCController {

    private static final Logger log = LoggerFactory.getLogger(NFCController.class); // ✅ ADD THIS

    private final NFCService nfcService;
    private final ProfileService profileService;

    public NFCController(NFCService nfcService, ProfileService profileService) {
        this.nfcService = nfcService;
        this.profileService = profileService;
    }

    /**
     * Generate NFC URL for a profile (WITHOUT context parameter)
     */
    @GetMapping("/generate-url/{profileId}")
    public ResponseEntity<Map<String, String>> generateNFCUrl(
            @PathVariable Long profileId,
            @RequestParam(required = false) String context,
            HttpServletRequest request) {

        Optional<Profile> profileOpt = profileService.getProfileById(profileId);

        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Profile profile = profileOpt.get();
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();

        // ✅ Generate URL WITHOUT context - profile page will read defaultMode from database
        String nfcUrl = nfcService.generateNFCUrl(baseUrl, profileId, null);

        Map<String, String> response = new HashMap<>();
        response.put("url", nfcUrl);
        response.put("profileId", profileId.toString());
        response.put("profileName", profile.getName());
        response.put("profileEmail", profile.getEmail());

        log.info("Generated NFC URL for profile {}: {}", profileId, nfcUrl);

        return ResponseEntity.ok(response);
    }

    /**
     * Parse NDEF message from NFC tag
     */
    @PostMapping("/parse-ndef")
    public ResponseEntity<Map<String, Object>> parseNDEF(@RequestBody Map<String, String> request) {
        String ndefMessage = request.get("ndef");

        if (ndefMessage == null || ndefMessage.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String url = nfcService.parseNDEFMessage(ndefMessage);

        if (url == null) {
            return ResponseEntity.badRequest().build();
        }

        Long profileId = nfcService.extractProfileId(url);

        Map<String, Object> response = new HashMap<>();
        response.put("url", url);
        response.put("profileId", profileId);
        response.put("valid", profileId != null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get NFC write instructions for a profile
     */
    @GetMapping("/write-instructions/{profileId}")
    public ResponseEntity<Map<String, String>> getWriteInstructions(
            @PathVariable Long profileId,
            @RequestParam(required = false) String context,
            HttpServletRequest request) {

        Optional<Profile> profileOpt = profileService.getProfileById(profileId);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String baseUrl = request.getScheme() + "://" + request.getServerName()
                + ":" + request.getServerPort();
        String nfcUrl = nfcService.generateNFCUrl(baseUrl, profileId, null); // ✅ NO CONTEXT

        String instructions = nfcService.generateWriteInstructions(profileOpt.get(), nfcUrl);

        Map<String, String> response = new HashMap<>();
        response.put("instructions", instructions);
        response.put("url", nfcUrl);

        return ResponseEntity.ok(response);
    }

    /**
     * Check NFC compatibility info
     */
    @GetMapping("/compatibility")
    public ResponseEntity<Map<String, String>> getCompatibilityInfo() {
        Map<String, String> response = new HashMap<>();
        response.put("info", nfcService.getNFCCompatibilityInfo());
        response.put("webNFCSupported", "false"); // Will be checked client-side
        return ResponseEntity.ok(response);
    }

    /**
     * Validate NFC URL
     */
    @PostMapping("/validate-url")
    public ResponseEntity<Map<String, Object>> validateUrl(@RequestBody Map<String, String> request) {
        String url = request.get("url");

        boolean isValid = nfcService.isValidNFCUrl(url);
        Long profileId = nfcService.extractProfileId(url);

        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        response.put("profileId", profileId);

        return ResponseEntity.ok(response);
    }
}
