package com.smartcard.digitalbusinesscard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.smartcard.digitalbusinesscard.entity.Profile;

@Service
public class VCardService {

    private static final Logger log = LoggerFactory.getLogger(VCardService.class);

    /**
     * Generate vCard with mode-specific bio
     */
    public String generateVCard(Profile profile) {
        StringBuilder vcard = new StringBuilder();

        vcard.append("BEGIN:VCARD\n");
        vcard.append("VERSION:3.0\n");

        // Full Name
        vcard.append("FN:").append(profile.getName()).append("\n");

        // Structured Name
        String[] nameParts = profile.getName().split(" ", 2);
        if (nameParts.length > 1) {
            vcard.append("N:").append(nameParts[1]).append(";").append(nameParts[0]).append("\n");
        } else {
            vcard.append("N:").append(profile.getName()).append(";\n");
        }

        // Organization/Title
        if (profile.getDesignation() != null) {
            vcard.append("TITLE:").append(profile.getDesignation()).append("\n");
        }

        // Email
        vcard.append("EMAIL;TYPE=INTERNET:").append(profile.getEmail()).append("\n");

        // Phone
        if (profile.getPhone() != null) {
            vcard.append("TEL;TYPE=CELL:").append(profile.getPhone()).append("\n");
        }

        // ✅ Use mode-specific bio
        String bio = getContextualBio(profile);
        if (bio != null && !bio.isEmpty()) {
            // Add mode indicator in note
            String defaultMode = profile.getDefaultMode();
            String modeLabel = defaultMode != null && !defaultMode.equals("general")
                    ? "[" + defaultMode.toUpperCase() + " MODE] "
                    : "";
            vcard.append("NOTE:").append(modeLabel).append(bio.replace("\n", "\\n")).append("\n");
        }

        // URLs
        if (profile.getLinkedin() != null) {
            vcard.append("URL;TYPE=LINKEDIN:").append(profile.getLinkedin()).append("\n");
        }
        if (profile.getGithub() != null) {
            vcard.append("URL;TYPE=GITHUB:").append(profile.getGithub()).append("\n");
        }
        if (profile.getPortfolio() != null) {
            vcard.append("URL;TYPE=PORTFOLIO:").append(profile.getPortfolio()).append("\n");
        }

        vcard.append("END:VCARD\n");

        log.info("Generated vCard for profile: {} (Mode: {})", profile.getName(), profile.getDefaultMode());
        return vcard.toString();
    }

    /**
     * Get bio based on profile's default mode
     */
    private String getContextualBio(Profile profile) {
        String defaultMode = profile.getDefaultMode();

        return switch (defaultMode != null ? defaultMode.toLowerCase() : "general") {
            case "recruiter" ->
                profile.getRecruiterBio() != null && !profile.getRecruiterBio().isEmpty()
                ? profile.getRecruiterBio()
                : profile.getAbout();
            case "client" ->
                profile.getClientBio() != null && !profile.getClientBio().isEmpty()
                ? profile.getClientBio()
                : profile.getAbout();
            case "professor" ->
                profile.getProfessorBio() != null && !profile.getProfessorBio().isEmpty()
                ? profile.getProfessorBio()
                : profile.getAbout();
            default ->
                profile.getAbout();
        };
    }
}
