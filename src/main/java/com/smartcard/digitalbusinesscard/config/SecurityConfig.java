package com.smartcard.digitalbusinesscard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the application
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    
    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/profile/**", "/css/**", "/js/**", "/images/**",
                        "/api/nfc/**", "/h2-console/**", "/test/**")
                .permitAll()
                .requestMatchers("/dashboard/**").authenticated() // ✅ This includes /dashboard/set-mode
                .anyRequest().authenticated())
                .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll())
                .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll())
                .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")) // ✅ Don't disable CSRF for dashboard endpoints
                .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())); // FIXED: New syntax

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
