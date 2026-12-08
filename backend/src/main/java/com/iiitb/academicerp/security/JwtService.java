package com.iiitb.academicerp.security;

import com.iiitb.academicerp.entity.Department;
import com.iiitb.academicerp.entity.Employee;
import com.iiitb.academicerp.repository.EmployeeRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";

    private final SecretKey signingKey;
    private final long expirationMs;
    private final EmployeeRepository employeeRepository;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs,
            EmployeeRepository employeeRepository) {
        byte[] rawBytes = secret.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = rawBytes.length >= 32 ? rawBytes : Arrays.copyOf(rawBytes, 32);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public AppUserPrincipal resolveUser(String email, String fallbackName, String oauthPicture) {
        String normalizedEmail = email != null ? email.trim() : "";
        Optional<Employee> employeeOpt = employeeRepository.findByEmailIgnoreCase(normalizedEmail);

        if (employeeOpt.isPresent()) {
            Employee emp = employeeOpt.get();
            Department dept = emp.getDepartment();
            String deptName = (dept != null && dept.getName() != null) ? dept.getName().trim() : "Unassigned";
            boolean isAdmin = "Admin".equalsIgnoreCase(deptName);

            String fullName = ((emp.getFirstName() != null ? emp.getFirstName().trim() : "") + " "
                    + (emp.getLastName() != null ? emp.getLastName().trim() : "")).trim();
            if (fullName.isEmpty()) {
                fullName = (fallbackName != null && !fallbackName.isBlank()) ? fallbackName : normalizedEmail;
            }
            String picture = (oauthPicture != null && !oauthPicture.isBlank()) ? oauthPicture : emp.getPhotographPath();
            String title = (emp.getTitle() != null && !emp.getTitle().isBlank())
                    ? emp.getTitle() : (isAdmin ? "Admin Employee" : "Employee");

            return new AppUserPrincipal(
                    emp.getEmail(), fullName, picture,
                    isAdmin ? ROLE_ADMIN : ROLE_USER, deptName, title
            );
        }

        String displayName = (fallbackName != null && !fallbackName.isBlank()) ? fallbackName : normalizedEmail;
        return new AppUserPrincipal(
                normalizedEmail, displayName, oauthPicture,
                ROLE_USER, "Non-Admin / General", "Authenticated User"
        );
    }

    public String generateToken(AppUserPrincipal principal) {
        Date now = new Date();
        return Jwts.builder()
                .subject(principal.getEmail())
                .claim("name", principal.getName())
                .claim("picture", principal.getPicture())
                .claim("role", principal.getRole())
                .claim("department", principal.getDepartment())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
