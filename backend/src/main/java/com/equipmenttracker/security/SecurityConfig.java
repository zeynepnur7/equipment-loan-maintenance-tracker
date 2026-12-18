package com.equipmenttracker.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .httpBasic(Customizer.withDefaults())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST, "/api/loans")
                        .hasRole("BORROWER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/loans/*/return-request")
                        .hasRole("BORROWER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/loans/*/return-confirm")
                        .hasRole("LAB_MANAGER")

                        .requestMatchers(HttpMethod.GET, "/api/csrf")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/loans/*/renew")
                        .hasRole("BORROWER")

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}