package com.smartcard.digitalbusinesscard.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.ScanLog;

/**
 * Repository interface for ScanLog entity operations
 */
@Repository
public interface ScanLogRepository extends JpaRepository<ScanLog, Long> {

    /**
     * Find scan logs by profile
     */
    List<ScanLog> findByProfileOrderByTimestampDesc(Profile profile);

    // ADD THIS METHOD - Used by AnalyticsService line 108 & 125
    List<ScanLog> findByProfile(Profile profile);

    /**
     * Find recent scan logs by profile (last 10)
     */
    List<ScanLog> findTop10ByProfileOrderByTimestampDesc(Profile profile);

    /**
     * Count total scans for a profile
     */
    long countByProfile(Profile profile);

    /**
     * Find scan logs by profile and date range
     */
    @Query("SELECT s FROM ScanLog s WHERE s.profile = :profile AND s.timestamp BETWEEN :startDate AND :endDate ORDER BY s.timestamp DESC")
    List<ScanLog> findByProfileAndTimestampBetween(@Param("profile") Profile profile,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // ADD THIS METHOD - Used by AnalyticsService line 143
    List<ScanLog> findByProfileAndTimestampAfter(Profile profile, LocalDateTime timestamp);

    /**
     * Count scans by context for a profile
     */
    @Query("SELECT s.context, COUNT(s) FROM ScanLog s WHERE s.profile = :profile GROUP BY s.context")
    List<Object[]> countByProfileGroupByContext(@Param("profile") Profile profile);
}
