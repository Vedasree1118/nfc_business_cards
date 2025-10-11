package com.smartcard.digitalbusinesscard.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Profile entity representing digital business card profiles
 */
@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    private String phone;
    private String designation;

    @Column(columnDefinition = "TEXT")
    private String about;

    @Column(columnDefinition = "TEXT")
    private String skills;

    private String linkedin;
    private String github;
    private String portfolio;

    @Column(name = "recruiter_bio", columnDefinition = "TEXT")
    private String recruiterBio;

    @Column(name = "client_bio", columnDefinition = "TEXT")
    private String clientBio;

    @Column(name = "professor_bio", columnDefinition = "TEXT")
    private String professorBio;

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "company_logo")
    private String companyLogo;

    @Column(name = "theme")
    private String theme;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ScanLog> scanLogs;

    @Column(name = "default_mode", length = 20)
    private String defaultMode = "general";

    // Constructors
    public Profile() {
    }

    public Profile(Long id, User user, String name, String email, String phone, String designation,
            String about, String skills, String linkedin, String github, String portfolio,
            String recruiterBio, String clientBio, String professorBio,
            String profilePicture, String companyLogo, String theme,
            LocalDateTime createdAt, LocalDateTime updatedAt, List<ScanLog> scanLogs) {
        this.id = id;
        this.user = user;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.designation = designation;
        this.about = about;
        this.skills = skills;
        this.linkedin = linkedin;
        this.github = github;
        this.portfolio = portfolio;
        this.recruiterBio = recruiterBio;
        this.clientBio = clientBio;
        this.professorBio = professorBio;
        this.profilePicture = profilePicture;
        this.companyLogo = companyLogo;
        this.theme = theme;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.scanLogs = scanLogs;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (theme == null) {
            theme = "default";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    public String getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(String portfolio) {
        this.portfolio = portfolio;
    }

    public String getRecruiterBio() {
        return recruiterBio;
    }

    public void setRecruiterBio(String recruiterBio) {
        this.recruiterBio = recruiterBio;
    }

    public String getClientBio() {
        return clientBio;
    }

    public void setClientBio(String clientBio) {
        this.clientBio = clientBio;
    }

    public String getProfessorBio() {
        return professorBio;
    }

    public void setProfessorBio(String professorBio) {
        this.professorBio = professorBio;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getCompanyLogo() {
        return companyLogo;
    }

    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ScanLog> getScanLogs() {
        return scanLogs;
    }

    public void setScanLogs(List<ScanLog> scanLogs) {
        this.scanLogs = scanLogs;
    }

    public String getDefaultMode() {
        return defaultMode != null ? defaultMode : "general";
    }

    public void setDefaultMode(String defaultMode) {
        this.defaultMode = defaultMode;
    }
}
