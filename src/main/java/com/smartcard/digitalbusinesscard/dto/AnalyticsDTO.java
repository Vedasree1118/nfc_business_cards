package com.smartcard.digitalbusinesscard.dto;

import java.util.Map;

/**
 * DTO for analytics data
 */
public class AnalyticsDTO {

    private long totalScans;
    private Map<String, Long> scansByContext;
    private Map<String, Long> scansByDevice;
    private Map<String, Long> scansByLocation;
    private Map<String, Long> scansByDate;

    // Constructors
    public AnalyticsDTO() {
    }

    public AnalyticsDTO(long totalScans, Map<String, Long> scansByContext, Map<String, Long> scansByDevice,
            Map<String, Long> scansByLocation, Map<String, Long> scansByDate) {
        this.totalScans = totalScans;
        this.scansByContext = scansByContext;
        this.scansByDevice = scansByDevice;
        this.scansByLocation = scansByLocation;
        this.scansByDate = scansByDate;
    }

    // Getters and Setters
    public long getTotalScans() {
        return totalScans;
    }

    public void setTotalScans(long totalScans) {
        this.totalScans = totalScans;
    }

    public Map<String, Long> getScansByContext() {
        return scansByContext;
    }

    public void setScansByContext(Map<String, Long> scansByContext) {
        this.scansByContext = scansByContext;
    }

    public Map<String, Long> getScansByDevice() {
        return scansByDevice;
    }

    public void setScansByDevice(Map<String, Long> scansByDevice) {
        this.scansByDevice = scansByDevice;
    }

    public Map<String, Long> getScansByLocation() {
        return scansByLocation;
    }

    public void setScansByLocation(Map<String, Long> scansByLocation) {
        this.scansByLocation = scansByLocation;
    }

    public Map<String, Long> getScansByDate() {
        return scansByDate;
    }

    public void setScansByDate(Map<String, Long> scansByDate) {
        this.scansByDate = scansByDate;
    }
}
