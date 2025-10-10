package com.smartcard.digitalbusinesscard.service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for Geolocation operations
 */
@Service
public class GeolocationService {

    private static final Logger log = LoggerFactory.getLogger(GeolocationService.class);

    /**
     * Get location from IP address
     */
    public String getLocation(String ipAddress) {
        // Placeholder implementation
        // In production, integrate with IP geolocation API
        if (ipAddress == null || ipAddress.isEmpty()) {
            log.warn("Empty IP address provided");
            return "Unknown";
        }

        if (ipAddress.equals("0:0:0:0:0:0:0:1") || ipAddress.equals("127.0.0.1")) {
            log.debug("Localhost IP detected: {}", ipAddress);
            return "Localhost";
        }

        log.info("Getting location for IP: {}", ipAddress);
        return "Unknown Location"; // Replace with actual geolocation API call
    }

    /**
     * Get device type from user agent string
     */
    public String getDeviceType(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "Unknown";
        }

        userAgent = userAgent.toLowerCase();

        if (userAgent.contains("mobile") || userAgent.contains("android") || userAgent.contains("iphone")) {
            return "Mobile";
        } else if (userAgent.contains("tablet") || userAgent.contains("ipad")) {
            return "Tablet";
        } else {
            return "Desktop";
        }
    }

    /**
     * Parse detailed device information
     */
    public String parseDeviceInfo(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "Unknown Device";
        }

        // Simple device detection
        if (userAgent.toLowerCase().contains("android")) {
            log.debug("Android device detected");
            return "Android Device";
        } else if (userAgent.toLowerCase().contains("iphone")) {
            return "iPhone";
        } else if (userAgent.toLowerCase().contains("ipad")) {
            return "iPad";
        } else if (userAgent.toLowerCase().contains("windows")) {
            return "Windows PC";
        } else if (userAgent.toLowerCase().contains("mac")) {
            return "Mac";
        } else if (userAgent.toLowerCase().contains("linux")) {
            return "Linux PC";
        }

        return "Unknown Device";
    }
}
