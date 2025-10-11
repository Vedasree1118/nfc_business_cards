package com.smartcard.digitalbusinesscard.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.repository.ProfileRepository;

/**
 * Service to manage profile default viewing modes Stores mode in DATABASE so
 * everyone sees the same default mode
 */
@Service
public class ProfileModeService {

    private final ProfileRepository profileRepository;

    public ProfileModeService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    /**
     * Set the default mode for a profile (SAVES TO DATABASE)
     */
    public void setProfileMode(Long profileId, String mode) {
        Optional<Profile> profileOpt = profileRepository.findById(profileId);
        if (profileOpt.isPresent()) {
            Profile profile = profileOpt.get();
            profile.setDefaultMode(mode);
            profileRepository.save(profile);
            System.out.println("✅ Mode saved to DB for profile " + profileId + ": " + mode);
        } else {
            System.err.println("❌ Profile not found: " + profileId);
        }
    }

    /**
     * Get the default mode for a profile (READS FROM DATABASE)
     */
    public String getProfileMode(Long profileId) {
        Optional<Profile> profileOpt = profileRepository.findById(profileId);
        if (profileOpt.isPresent()) {
            String mode = profileOpt.get().getDefaultMode();
            System.out.println("📖 Retrieved mode from DB for profile " + profileId + ": " + mode);
            return mode;
        }
        System.out.println("⚠️ Profile not found, using default: general");
        return "general";
    }

    /**
     * Clear mode for a profile (reset to general)
     */
    public void clearProfileMode(Long profileId) {
        setProfileMode(profileId, "general");
    }
}
