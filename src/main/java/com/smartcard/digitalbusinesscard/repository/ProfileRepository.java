package com.smartcard.digitalbusinesscard.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.User;

/**
 * Repository interface for Profile entity operations
 */
@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    /**
     * Find all profiles by user
     */
    List<Profile> findByUser(User user);

    /**
     * Find profile by id and user (for security)
     */
    Optional<Profile> findByIdAndUser(Long id, User user);

    /**
     * Find profiles by user id
     */
    List<Profile> findByUserId(Long userId);
}
