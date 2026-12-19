package com.equipmenttracker.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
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

        AuthenticationEntryPoint unauthorized = (request, response, exception) -> {
            if (!"XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                response.setHeader("WWW-Authenticate", "Basic realm=\"Realm\"");
            }
            response.setStatus(401);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication is required.\"}");
        };

        AccessDeniedHandler forbidden = (request, response, exception) -> {
            response.setStatus(403);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"code\":\"FORBIDDEN\",\"message\":\"Access is denied.\"}");
        };

        http
            .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))

            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden))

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

                    .requestMatchers(HttpMethod.POST, "/api/waiting-requests")
                    .hasRole("BORROWER")

                .requestMatchers(HttpMethod.GET, "/api/csrf")
                .authenticated()

                .anyRequest().denyAll()
            );

        return http.build();
    }
}