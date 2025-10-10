package com.smartcard.digitalbusinesscard.service;

import com.smartcard.digitalbusinesscard.entity.Profile;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for vCard generation operations
 */
@Service
public class VCardService {

    private static final Logger log = LoggerFactory.getLogger(VCardService.class);

    /**
     * Generate vCard (VCF) format from profile
     */
    public String generateVCard(Profile profile) {
        StringBuilder vcard = new StringBuilder();

        vcard.append("BEGIN:VCARD\n");
        vcard.append("VERSION:3.0\n");

        // Full Name
        vcard.append("FN:").append(profile.getName()).append("\n");

        // Structured Name (Last;First)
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
        if (profile.getPhone() != null && !profile.getPhone().isEmpty()) {
            vcard.append("TEL;TYPE=CELL:").append(profile.getPhone()).append("\n");
        }

        // URLs
        if (profile.getLinkedin() != null && !profile.getLinkedin().isEmpty()) {
            vcard.append("URL;TYPE=LinkedIn:").append(profile.getLinkedin()).append("\n");
        }

        if (profile.getGithub() != null && !profile.getGithub().isEmpty()) {
            vcard.append("URL;TYPE=GitHub:").append(profile.getGithub()).append("\n");
        }

        if (profile.getPortfolio() != null && !profile.getPortfolio().isEmpty()) {
            vcard.append("URL;TYPE=Portfolio:").append(profile.getPortfolio()).append("\n");
        }

        // Note/About
        if (profile.getAbout() != null && !profile.getAbout().isEmpty()) {
            vcard.append("NOTE:").append(profile.getAbout().replace("\n", "\\n")).append("\n");
        }

        vcard.append("END:VCARD\n");

        log.debug("VCard generated for profile: {}", profile.getName());
        return vcard.toString();
    }
}
