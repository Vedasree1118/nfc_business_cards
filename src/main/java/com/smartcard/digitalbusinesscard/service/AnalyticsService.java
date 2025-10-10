package com.smartcard.digitalbusinesscard.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.smartcard.digitalbusinesscard.dto.AnalyticsDTO;
import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.ScanLog;
import com.smartcard.digitalbusinesscard.repository.ScanLogRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for Analytics operations
 */
@Service
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    private final ScanLogRepository scanLogRepository;
    private final GeolocationService geolocationService;

    public AnalyticsService(ScanLogRepository scanLogRepository, GeolocationService geolocationService) {
        this.scanLogRepository = scanLogRepository;
        this.geolocationService = geolocationService;
    }

    /**
     * Log profile scan analytics
     */
    public void logScan(Profile profile, String deviceInfo, String ipAddress, String location, String context) {
        log.info("Profile scan logged - Profile ID: {}, Device: {}, IP: {}, Location: {}, Context: {}",
                profile.getId(), deviceInfo, ipAddress, location, context);

        try {
            // Get enhanced location
            String enhancedLocation = geolocationService.getLocation(ipAddress);

            ScanLog scanLog = new ScanLog();
            scanLog.setProfile(profile);
            scanLog.setDeviceInfo(deviceInfo);
            scanLog.setIpAddress(ipAddress);
            scanLog.setLocation(enhancedLocation);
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

    /**
     * Get scans grouped by device type
     */
    public Map<String, Long> getScansByDevice(Profile profile) {
        try {
            List<ScanLog> scans = scanLogRepository.findByProfile(profile);
            return scans.stream()
                    .collect(Collectors.groupingBy(
                            scan -> geolocationService.getDeviceType(scan.getDeviceInfo()),
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("Failed to get scans by device for profile ID: {}", profile.getId(), e);
            return new HashMap<>();
        }
    }

    /**
     * Get scans grouped by location
     */
    public Map<String, Long> getScansByLocation(Profile profile) {
        try {
            List<ScanLog> scans = scanLogRepository.findByProfile(profile);
            return scans.stream()
                    .collect(Collectors.groupingBy(
                            ScanLog::getLocation,
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("Failed to get scans by location for profile ID: {}", profile.getId(), e);
            return new HashMap<>();
        }
    }

    /**
     * Get scans grouped by date (last 30 days)
     */
    public Map<String, Long> getScansByDate(Profile profile, int days) {
        try {
            LocalDateTime startDate = LocalDateTime.now().minusDays(days);
            List<ScanLog> scans = scanLogRepository.findByProfileAndTimestampAfter(profile, startDate);

            return scans.stream()
                    .collect(Collectors.groupingBy(
                            scan -> scan.getTimestamp().toLocalDate().toString(),
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("Failed to get scans by date for profile ID: {}", profile.getId(), e);
            return new HashMap<>();
        }
    }

    /**
     * Get comprehensive analytics
     */
    public AnalyticsDTO getComprehensiveAnalytics(Profile profile) {
        AnalyticsDTO analytics = new AnalyticsDTO();

        analytics.setTotalScans(getTotalScans(profile));
        analytics.setScansByContext(getScansByContext(profile));
        analytics.setScansByDevice(getScansByDevice(profile));
        analytics.setScansByLocation(getScansByLocation(profile));
        analytics.setScansByDate(getScansByDate(profile, 30));

        return analytics;
    }

    /**
     * Get scans for date range
     */
    public List<ScanLog> getScansByDateRange(Profile profile, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            return scanLogRepository.findByProfileAndTimestampBetween(profile, startDate, endDate);
        } catch (Exception e) {
            log.error("Failed to get scans by date range for profile ID: {}", profile.getId(), e);
            return List.of();
        }
    }
}
