package com.smartcard.digitalbusinesscard.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.smartcard.digitalbusinesscard.entity.Profile;
import com.smartcard.digitalbusinesscard.entity.User;
import com.smartcard.digitalbusinesscard.repository.ProfileRepository;
import com.smartcard.digitalbusinesscard.repository.UserRepository;
import com.smartcard.digitalbusinesscard.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initialize demo data ONLY if it doesn't exist This preserves user
 * registrations across restarts
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository, ProfileRepository profileRepository, UserService userService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        initializeDemoUsers();
    }

    private void initializeDemoUsers() {
        // Create demo user 1 if doesn't exist
        if (!userRepository.existsByUsername("demo_user")) {
            log.info("Creating demo_user account...");
            User demoUser = userService.registerUser("demo_user", "demo@example.com", "password123");
            createDemoProfile1(demoUser);
            log.info("Demo user 'demo_user' created successfully! Login: demo_user / password123");
        } else {
            log.info("Demo user 'demo_user' already exists.");
        }

        // Create admin user if doesn't exist
        if (!userRepository.existsByUsername("admin_user")) {
            log.info("Creating admin_user account...");
            User adminUser = userService.registerUser("admin_user", "admin@example.com", "password123");
            createDemoProfile2(adminUser);
            log.info("Admin user 'admin_user' created successfully! Login: admin_user / password123");
        } else {
            log.info("Admin user 'admin_user' already exists.");
        }

        // Log total user count
        long totalUsers = userRepository.count();
        long totalProfiles = profileRepository.count();
        log.info("=================================================");
        log.info("DATABASE STATUS:");
        log.info("Total Users: {}", totalUsers);
        log.info("Total Profiles: {}", totalProfiles);
        log.info("=================================================");
        log.info("DEMO ACCOUNTS (if you need to test):");
        log.info("1. Username: demo_user  | Password: password123");
        log.info("2. Username: admin_user | Password: password123");
        log.info("=================================================");
    }

    private void createDemoProfile1(User user) {
        if (profileRepository.findByUser(user).isEmpty()) {
            Profile profile = new Profile();
            profile.setUser(user);
            profile.setName("Demo User");
            profile.setEmail("demo@example.com");
            profile.setPhone("+1 (555) 123-4567");
            profile.setDesignation("Full Stack Developer");
            profile.setAbout("Passionate developer with experience in building modern web applications. This is a demo account - feel free to explore!");
            profile.setSkills("Java, Spring Boot, React, JavaScript, MySQL, Docker, Kubernetes");
            profile.setLinkedin("https://linkedin.com/in/demouser");
            profile.setGithub("https://github.com/demouser");
            profile.setPortfolio("https://demouser.dev");
            profile.setRecruiterBio("Experienced developer seeking new opportunities in full-stack development. Strong background in Java and modern web technologies.");
            profile.setClientBio("Professional developer available for consulting and freelance projects. Specializing in enterprise web applications.");
            profile.setProfessorBio("Software engineering professional with strong teaching background and passion for education.");
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            profileRepository.save(profile);
        }
    }

    private void createDemoProfile2(User user) {
        if (profileRepository.findByUser(user).isEmpty()) {
            Profile profile = new Profile();
            profile.setUser(user);
            profile.setName("Admin User");
            profile.setEmail("admin@example.com");
            profile.setPhone("+1 (555) 987-6543");
            profile.setDesignation("System Administrator");
            profile.setAbout("System administrator account for testing and demo purposes. Welcome to Digital Business Card!");
            profile.setSkills("System Administration, DevOps, Security, Cloud Computing, AWS, Azure");
            profile.setLinkedin("https://linkedin.com/in/adminuser");
            profile.setGithub("https://github.com/adminuser");
            profile.setPortfolio("https://adminuser.com");
            profile.setRecruiterBio("Experienced system administrator with expertise in infrastructure management and cloud technologies.");
            profile.setClientBio("Available for infrastructure consulting and system optimization. Expert in cloud migrations and DevOps practices.");
            profile.setProfessorBio("Technology professional with strong background in systems architecture and security.");
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            profileRepository.save(profile);
        }
    }
}
