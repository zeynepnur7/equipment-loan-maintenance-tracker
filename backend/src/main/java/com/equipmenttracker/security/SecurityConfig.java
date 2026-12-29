package com.equipmenttracker.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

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
            writeError(response, 401,
                    "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication is required.\"}");
        };

        AccessDeniedHandler forbidden = (request, response, exception) -> {
            writeError(response, 403,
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

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/loans/*/renew")
                        .hasRole("BORROWER")

                        .requestMatchers(HttpMethod.POST, "/api/waiting-requests")
                        .hasRole("BORROWER")

                        .requestMatchers(HttpMethod.POST, "/api/equipment")
                        .hasRole("LAB_MANAGER")

                        .requestMatchers(HttpMethod.GET, "/api/equipment")
                        .authenticated()

                        .requestMatchers(HttpMethod.PUT, "/api/equipment/*")
                        .hasRole("LAB_MANAGER")

                        .requestMatchers(HttpMethod.POST, "/api/equipment/*/retire")
                        .hasRole("LAB_MANAGER")

                        .requestMatchers(HttpMethod.DELETE, "/api/equipment/*")
                        .hasRole("LAB_MANAGER")

                        .requestMatchers(HttpMethod.GET, "/api/equipment/*")
                        .authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/csrf")
                        .authenticated()

                        .requestMatchers(HttpMethod.GET, "/actuator/health")
                        .permitAll()


                        .requestMatchers(
                                HttpMethod.GET, "/api/maintenance")
                        .hasAnyRole("TECHNICIAN", "LAB_MANAGER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/maintenance",
                                "/api/maintenance/*/start",
                                "/api/maintenance/*/complete")
                        .hasRole("TECHNICIAN")

                        .requestMatchers(
                                HttpMethod.PUT, "/api/maintenance/*")
                        .hasRole("TECHNICIAN")


                        .requestMatchers(
                                HttpMethod.GET, "/api/loans/overdue")
                        .hasRole("LAB_MANAGER")

                        .anyRequest().denyAll()
                );

        return http.build();
    }

    private static void writeError(
            HttpServletResponse response, int status, String body)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(body);
    }
}