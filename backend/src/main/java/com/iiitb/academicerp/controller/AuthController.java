package com.iiitb.academicerp.controller;

import com.iiitb.academicerp.security.AppUserPrincipal;
import com.iiitb.academicerp.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final String googleClientId;

    public AuthController(
            JwtService jwtService,
            @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId) {
        this.jwtService = jwtService;
        this.googleClientId = googleClientId;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(Authentication authentication) {
        AppUserPrincipal user;
        String effectiveRole;

        if (authentication.getPrincipal() instanceof AppUserPrincipal appUser) {
            user = appUser;
            effectiveRole = appUser.getRole();
        } else {
            String email = authentication.getName();
            user = jwtService.resolveUser(email, email, null);
            boolean hasAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch("ROLE_ADMIN"::equals);
            effectiveRole = hasAdmin ? "ROLE_ADMIN" : user.getRole();
        }

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("name", user.getName());
        profile.put("email", user.getEmail());
        profile.put("picture", user.getPicture());
        profile.put("role", effectiveRole);
        profile.put("department", user.getDepartment());
        profile.put("title", user.getTitle());
        profile.put("admin", "ROLE_ADMIN".equals(effectiveRole));
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/config-status")
    public ResponseEntity<Map<String, Object>> getOAuthConfigStatus() {
        boolean configured = googleClientId != null
                && !googleClientId.isBlank()
                && !"YOUR_GOOGLE_CLIENT_ID".equals(googleClientId.trim());
        return ResponseEntity.ok(Map.of(
                "oauthConfigured", configured,
                "loginUrl", "/oauth2/authorization/google"
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
