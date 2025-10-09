-- Sample data for testing with MySQL database
-- Password for both users is 'password123' (BCrypt encoded)

INSERT IGNORE INTO users (id, username, email, password) VALUES 
(1, 'john_doe', 'john@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl.k5OGdO4e'),
(2, 'jane_smith', 'jane@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl.k5OGdO4e');

INSERT INTO profiles (id, user_id, name, email, phone, designation, about, skills, linkedin, github, portfolio, recruiter_bio, client_bio, professor_bio, created_at, updated_at) VALUES 
(1, 1, 'John Doe', 'john@example.com', '+1 (555) 123-4567', 'Full Stack Developer', 
 'Passionate full-stack developer with 5+ years of experience in building scalable web applications.', 
 'Java, Spring Boot, React, JavaScript, MySQL, AWS', 
 'https://linkedin.com/in/johndoe', 'https://github.com/johndoe', 'https://johndoe.dev',
 'Experienced software engineer seeking new opportunities. Proven track record of delivering high-quality solutions.',
 'Professional developer available for freelance projects. Specializing in modern web technologies.',
 'Computer Science professional with strong academic background and industry experience.',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 'Jane Smith', 'jane@example.com', '+1 (555) 987-6543', 'UI/UX Designer', 
 'Creative UI/UX designer focused on creating beautiful and intuitive user experiences.', 
 'Figma, Adobe XD, Sketch, HTML, CSS, JavaScript', 
 'https://linkedin.com/in/janesmith', 'https://github.com/janesmith', 'https://janesmith.design',
 'Senior UI/UX Designer with expertise in user-centered design principles.',
 'Available for design consulting and freelance projects.',
 'Design researcher interested in human-computer interaction and accessibility.',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);