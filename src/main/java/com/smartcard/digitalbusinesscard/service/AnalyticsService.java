package com.smartcard.digitalbusinesscard.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.ScanLog;
import com.smartcard.digitalbusinesscard.repository.ScanLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service class for Analytics operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final ScanLogRepository scanLogRepository;

    /**
     * Log profile scan analytics
     */
    public void logScan(Profile profile, String deviceInfo, String ipAddress, String location, String context) {
        log.info("Profile scan logged - Profile ID: {}, Device: {}, IP: {}, Location: {}, Context: {}",
                profile.getId(), deviceInfo, ipAddress, location, context);

        try {
            ScanLog scanLog = new ScanLog();
            scanLog.setProfile(profile);
            scanLog.setDeviceInfo(deviceInfo);
            scanLog.setIpAddress(ipAddress);
            scanLog.setLocation(location);
            scanLog.setContext(context != null ? context : "general");
            scanLog.setTimestamp(LocalDateTime.now());

            scanLogRepository.save(scanLog);
            log.debug("Scan log saved successfully for profile ID: {}", profile.getId());
        } catch (Exception e) {
            log.error("Failed to save scan log for profile ID: {}", profile.getId(), e);
        }
    }

    /**
     * Get total scans for a profile
     */
    public long getTotalScans(Profile profile) {
        try {
            return scanLogRepository.countByProfile(profile);
        } catch (Exception e) {
            log.error("Failed to get total scans for profile ID: {}", profile.getId(), e);
            return 0;
        }
    }

    /**
     * Get recent scans for a profile
     */
    public List<ScanLog> getRecentScans(Profile profile) {
        try {
            return scanLogRepository.findTop10ByProfileOrderByTimestampDesc(profile);
        } catch (Exception e) {
            log.error("Failed to get recent scans for profile ID: {}", profile.getId(), e);
            return List.of();
        }
    }

    /**
     * Get scans grouped by context
     */
    public Map<String, Long> getScansByContext(Profile profile) {
        try {
            List<Object[]> results = scanLogRepository.countByProfileGroupByContext(profile);
            Map<String, Long> scansByContext = new HashMap<>();

            for (Object[] result : results) {
                String context = (String) result[0];
                Long count = (Long) result[1];
                scansByContext.put(context != null ? context : "general", count);
            }

            return scansByContext;
        } catch (Exception e) {
            log.error("Failed to get scans by context for profile ID: {}", profile.getId(), e);
            return new HashMap<>();
        }
    }
}
