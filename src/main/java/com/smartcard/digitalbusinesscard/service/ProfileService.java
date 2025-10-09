package com.smartcard.digitalbusinesscard.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.repository.ProfileRepository;

import lombok.RequiredArgsConstructor;

/**
 * Service class for Profile-related operations
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    /**
     * Get all profiles for a user
     */
    public List<Profile> getProfilesByUser(User user) {
        return profileRepository.findByUser(user);
    }

    /**
     * Get profile by ID
     */
    public Optional<Profile> getProfileById(Long id) {
        return profileRepository.findById(id);
    }

    /**
     * Get profile by ID and user (for security)
     */
    public Optional<Profile> getProfileByIdAndUser(Long id, User user) {
        return profileRepository.findByIdAndUser(id, user);
    }

    /**
     * Save or update a profile
     */
    public Profile saveProfile(Profile profile) {
        return profileRepository.save(profile);
    }

    /**
     * Create a new profile for a user
     */
    public Profile createProfile(User user, String name, String email) {
        Profile profile = new Profile();
        profile.setUser(user);
        profile.setName(name);
        profile.setEmail(email);
        return profileRepository.save(profile);
    }

    /**
     * Delete a profile
     */
    public void deleteProfile(Long id) {
        profileRepository.deleteById(id);
    }

    /**
     * Get contextual bio based on context parameter
     */
    public String getContextualBio(Profile profile, String context) {
        if (context == null || context.isEmpty()) {
            return profile.getAbout() != null ? profile.getAbout() : "No bio available";
        }

        return switch (context.toLowerCase()) {
            case "recruiter" -> profile.getRecruiterBio() != null && !profile.getRecruiterBio().isEmpty()
                    ? profile.getRecruiterBio()
                    : profile.getAbout();
            case "client" -> profile.getClientBio() != null && !profile.getClientBio().isEmpty()
                    ? profile.getClientBio()
                    : profile.getAbout();
            case "professor" -> profile.getProfessorBio() != null && !profile.getProfessorBio().isEmpty()
                    ? profile.getProfessorBio()
                    : profile.getAbout();
            default -> profile.getAbout() != null ? profile.getAbout() : "No bio available";
        };
    }
}
