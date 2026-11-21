package com.redcy.webdev2.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redcy.webdev2.dto.CsrfTokenDTO;
import com.redcy.webdev2.dto.ErrorResponse;
import com.redcy.webdev2.dto.LoginRequest;
import com.redcy.webdev2.dto.UserProfileDTO;
import com.redcy.webdev2.model.ClinicAccount;
import com.redcy.webdev2.repository.ClinicAccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;
    private final ClinicAccountRepository accountRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository,
            ClinicAccountRepository accountRepository) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
        this.accountRepository = accountRepository;
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenDTO> getCsrfToken(CsrfToken csrfToken) {
        return ResponseEntity.ok(new CsrfTokenDTO(
                csrfToken.getHeaderName(),
                csrfToken.getParameterName(),
                csrfToken.getToken()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            loginRequest.getUsername().trim(),
                            loginRequest.getPassword()
                    )
            );

            // Prevent session fixation by creating/changing session ID on authentication
            if (request.getSession(false) != null) {
                request.changeSessionId();
            } else {
                request.getSession(true);
            }

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            // Rotate CSRF token on authentication state change
            CsrfToken freshToken = csrfTokenRepository.generateToken(request);
            csrfTokenRepository.saveToken(freshToken, request, response);

            return ResponseEntity.ok(buildProfile(authentication));
        } catch (AuthenticationException ex) {
            ErrorResponse error = new ErrorResponse(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Invalid username or password.",
                    LocalDateTime.now(),
                    null
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDTO> currentUser(Authentication authentication) {
        return ResponseEntity.ok(buildProfile(authentication));
    }

    private UserProfileDTO buildProfile(Authentication authentication) {
        String username = authentication.getName();
        return accountRepository.findByUsernameIgnoreCase(username)
                .map(this::toProfile)
                .orElseGet(() -> {
                    String role = authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .filter(a -> a.startsWith("ROLE_"))
                            .map(a -> a.substring("ROLE_".length()))
                            .findFirst()
                            .orElse("STAFF_READER");
                    return new UserProfileDTO(null, username, username, role);
                });
    }

    private UserProfileDTO toProfile(ClinicAccount account) {
        return new UserProfileDTO(
                account.getId(),
                account.getUsername(),
                account.getFullName(),
                account.getRole()
        );
    }
}
