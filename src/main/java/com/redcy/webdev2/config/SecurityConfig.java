package com.redcy.webdev2.config;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
                new RequestAttributeSecurityContextRepository(),
                new HttpSessionSecurityContextRepository()
        );
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
        repository.setHeaderName("X-CSRF-TOKEN");
        return repository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository) throws Exception {

        CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();
        csrfRequestHandler.setCsrfRequestAttributeName(null);

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(csrfRequestHandler)
                )
                .securityContext(sc -> sc.securityContextRepository(securityContextRepository))
                .sessionManagement(sm -> sm.sessionFixation().migrateSession())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                writeJsonError(
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "Authentication required. Please sign in."))
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            String message = (accessDeniedException instanceof CsrfException)
                                    ? "CSRF token missing or invalid. Refresh /api/auth/csrf and retry."
                                    : "Access denied. Insufficient role permissions for this operation.";
                            writeJsonError(response, HttpStatus.FORBIDDEN, message);
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // Public static assets for same-origin vanilla JS frontend
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                        // Public CORS preflight, minimal health check, and session auth bootstrap endpoints
                        .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/health", "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/logout").permitAll()
                        // Legacy Week 4/5 Thymeleaf routes retained for backward compatibility
                        .requestMatchers("/tasks/**", "/products/**").permitAll()
                        // Current-user check requires an active authenticated session
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        // Read endpoints: permitted for both STAFF_READER and CLINIC_MANAGER
                        .requestMatchers(HttpMethod.GET,
                                "/api/pets", "/api/pets/**",
                                "/api/owners", "/api/owners/**",
                                "/api/veterinarians",
                                "/api/appointments")
                        .hasAnyRole("STAFF_READER", "CLINIC_MANAGER")
                        // Mutation & workflow endpoints: restricted to CLINIC_MANAGER only
                        .requestMatchers(HttpMethod.POST, "/api/pets/**", "/api/owners/**", "/api/appointments/**")
                        .hasRole("CLINIC_MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/pets/**", "/api/owners/**")
                        .hasRole("CLINIC_MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/pets/**", "/api/owners/**")
                        .hasRole("CLINIC_MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/pets/**", "/api/owners/**")
                        .hasRole("CLINIC_MANAGER")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    private void writeJsonError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        String json = "{\"status\":" + status.value()
                + ",\"message\":\"" + escaped
                + "\",\"timestamp\":\"" + LocalDateTime.now()
                + "\",\"errors\":null}";
        response.getWriter().write(json);
    }
}
