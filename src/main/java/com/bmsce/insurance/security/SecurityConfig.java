package com.bmsce.insurance.security;

import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.service.SecurityAuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spring Security configuration with BCrypt hashing, role-based access control,
 * and automatic logging of unauthorized access attempts into MySQL.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityAuditService securityAuditService;
    private final ObjectMapper objectMapper;

    public SecurityConfig(SecurityAuditService securityAuditService, ObjectMapper objectMapper) {
        this.securityAuditService = securityAuditService;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Static frontend pages and assets
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                // Public authentication & product browsing endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()
                // Admin-only routes
                .requestMatchers("/api/security/**", "/api/reports/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/customers").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/customers").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/policies/*/approve", "/api/policies/*/reject").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/claims/*/review", "/api/claims/*/approve", "/api/claims/*/reject", "/api/claims/*/settle").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/claims/*/documents/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/claims/*/documents/*").hasRole("ADMIN")
                // All other API endpoints require authentication
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(restAuthenticationEntryPoint())
                .accessDeniedHandler(restAccessDeniedHandler())
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(java.util.List.of("http://localhost:4200"));
        configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(java.util.List.of("Content-Type", "Accept"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            String ip = securityAuditService.extractClientIp(request);
            securityAuditService.recordSecurityEvent(
                    "UNAUTHENTICATED_API_ACCESS",
                    Severity.MEDIUM,
                    "anonymous",
                    ip,
                    request.getRequestURI(),
                    "Unauthenticated request blocked on protected endpoint: " + request.getMethod() + " " + request.getRequestURI()
            );
            writeErrorJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Authentication required. Please sign in first.");
        };
    }

    @Bean
    public AccessDeniedHandler restAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "unknown";
            String ip = securityAuditService.extractClientIp(request);
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS",
                    Severity.HIGH,
                    username,
                    ip,
                    request.getRequestURI(),
                    "User '" + username + "' attempted unauthorized access to " + request.getMethod() + " " + request.getRequestURI()
            );
            writeErrorJson(response, HttpServletResponse.SC_FORBIDDEN,
                    "Access denied: insufficient privileges for this operation.");
        };
    }

    private void writeErrorJson(HttpServletResponse response, int status, String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status);
        body.put("message", message);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
