package com.smartcard.digitalbusinesscard.service;

import com.smartcard.digitalbusinesscard.entity.Profile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Service for NFC tag operations
 */
@Service
public class NFCService {

    private static final Logger logger = LoggerFactory.getLogger(NFCService.class);
    private static final String NFC_URL_PREFIX = "https://nfc.card/";

    /**
     * Generate NFC URL for profile
     */
    public String generateNFCUrl(String baseUrl, Long profileId, String context) {
        StringBuilder url = new StringBuilder(baseUrl);
        url.append("/profile/").append(profileId);

        if (context != null && !context.isEmpty()) {
            url.append("?context=").append(context);
        }

        logger.debug("Generated NFC URL: {}", url);
        return url.toString();
    }

    /**
     * Generate NDEF message for NFC tag (URL Record)
     */
    public String generateNDEFMessage(String url) {
        // NDEF format: URL record
        // Format: [Record Header][Type Length][Payload Length][Type][Payload]

        // For simplicity, return the URL with identifier
        String ndefData = "URI:" + url;
        String encoded = Base64.getEncoder().encodeToString(ndefData.getBytes(StandardCharsets.UTF_8));

        logger.debug("Generated NDEF message for URL: {}", url);
        return encoded;
    }

    /**
     * Parse NDEF message from NFC tag
     */
    public String parseNDEFMessage(String ndefMessage) {
        try {
            byte[] decoded = Base64.getDecoder().decode(ndefMessage);
            String data = new String(decoded, StandardCharsets.UTF_8);

            if (data.startsWith("URI:")) {
                return data.substring(4);
            }

            return data;
        } catch (Exception e) {
            logger.error("Failed to parse NDEF message", e);
            return null;
        }
    }

    /**
     * Validate NFC URL format
     */
    public boolean isValidNFCUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }

        // Check if URL contains profile ID
        return url.matches(".*/profile/\\d+.*");
    }

    /**
     * Extract profile ID from NFC URL
     */
    public Long extractProfileId(String url) {
        try {
            String[] parts = url.split("/profile/");
            if (parts.length < 2) {
                return null;
            }

            String idPart = parts[1].split("\\?")[0];
            return Long.parseLong(idPart);
        } catch (Exception e) {
            logger.error("Failed to extract profile ID from URL: {}", url, e);
            return null;
        }
    }

    /**
     * Generate NFC write instructions
     */
    public String generateWriteInstructions(Profile profile, String nfcUrl) {
        StringBuilder instructions = new StringBuilder();
        instructions.append("=== NFC Tag Write Instructions ===\n\n");
        instructions.append("Profile: ").append(profile.getName()).append("\n");
        instructions.append("URL to write: ").append(nfcUrl).append("\n\n");
        instructions.append("Steps:\n");
        instructions.append("1. Use an NFC writing app (NFC Tools, TagWriter, etc.)\n");
        instructions.append("2. Select 'Write' or 'Add Record'\n");
        instructions.append("3. Choose 'URL/URI' record type\n");
        instructions.append("4. Paste the URL above\n");
        instructions.append("5. Hold your phone near the NFC tag to write\n");
        instructions.append("6. Test by tapping the tag with another NFC-enabled device\n");

        return instructions.toString();
    }

    /**
     * Check if device supports NFC (for documentation)
     */
    public String getNFCCompatibilityInfo() {
        return """
                === NFC Compatibility ===
                
                Supported Devices:
                - Most Android phones (Android 4.0+)
                - iPhone 7 and newer (iOS 13+)
                - iPhone XS/XR and newer (background reading)
                
                Supported Browsers:
                - Chrome for Android (WebNFC API)
                - Samsung Internet
                - Opera Mobile
                
                Note: iOS Safari requires NFC tag to be in NDEF format.
                Writing tags is only supported on Android via WebNFC API.
                """;
    }
}
