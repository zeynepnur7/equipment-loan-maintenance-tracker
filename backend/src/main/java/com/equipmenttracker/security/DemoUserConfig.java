package com.equipmenttracker.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class DemoUserConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${TRACKER_BORROWER_PASSWORD:}")
            String borrowerPassword,
            @Value("${TRACKER_MANAGER_PASSWORD:}")
            String managerPassword,
            @Value("${TRACKER_TECHNICIAN_PASSWORD:}")
            String technicianPassword) {

        List<UserDetails> users = new ArrayList<>();

        addUser(users, encoder, "BORROWER-1",
                borrowerPassword, "BORROWER");

        addUser(users, encoder, "MANAGER-1",
                managerPassword, "LAB_MANAGER");

        addUser(users, encoder, "TECHNICIAN-1",
                technicianPassword, "TECHNICIAN");

        return new InMemoryUserDetailsManager(users);
    }

    private void addUser(
            List<UserDetails> users,
            PasswordEncoder encoder,
            String username,
            String password,
            String role) {

        if (password.isBlank()) {
            return;
        }

        users.add(User.withUsername(username)
                .password(encoder.encode(password))
                .roles(role)
                .build());
    }
}