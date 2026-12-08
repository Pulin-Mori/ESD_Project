package com.iiitb.academicerp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.academicerp.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;
    private final String frontendUrl;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtService jwtService,
            ObjectMapper objectMapper,
            @Value("${app.frontend.url:http://localhost:5173}") String frontendUrl) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ClientRegistrationRepository clientRegistrationRepository) throws Exception {

        DefaultOAuth2AuthorizationRequestResolver authRequestResolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository, "/oauth2/authorization");
        authRequestResolver.setAuthorizationRequestCustomizer(customizer ->
                customizer.additionalParameters(params -> params.put("prompt", "select_account"))
        );

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) -> writeJsonError(
                                res, HttpStatus.UNAUTHORIZED,
                                "Authentication required: Please log in using Google OAuth 2.0.", req.getRequestURI()))
                        .accessDeniedHandler((req, res, deniedEx) -> writeJsonError(
                                res, HttpStatus.FORBIDDEN,
                                "Access denied: Only employees belonging to the Admin department (ROLE_ADMIN) can perform this action.",
                                req.getRequestURI()))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/config-status", "/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/courses/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/courses/**", "/api/specialisations/**").hasAnyRole("ADMIN", "USER")
                        .requestMatchers("/api/auth/**").authenticated()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(a -> a.authorizationRequestResolver(authRequestResolver))
                        .successHandler((req, res, authentication) -> {
                            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
                            String email = oauth2User.getAttribute("email");
                            if (email == null || email.isBlank()) {
                                res.sendRedirect(UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                                        .queryParam("error", "Google account did not provide an email address.")
                                        .build().encode().toUriString());
                                return;
                            }
                            AppUserPrincipal principal = jwtService.resolveUser(
                                    email, oauth2User.getAttribute("name"), oauth2User.getAttribute("picture"));
                            String token = jwtService.generateToken(principal);
                            if (req.getSession(false) != null) {
                                req.getSession(false).invalidate();
                            }
                            res.sendRedirect(UriComponentsBuilder.fromUriString(frontendUrl + "/oauth2/callback")
                                    .queryParam("token", token).build().toUriString());
                        })
                        .failureHandler((req, res, authEx) -> {
                            String msg = authEx.getLocalizedMessage() != null
                                    ? authEx.getLocalizedMessage() : "Google OAuth 2.0 authentication failed.";
                            res.sendRedirect(UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                                    .queryParam("error", msg).build().encode().toUriString());
                        })
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void writeJsonError(HttpServletResponse response, HttpStatus status, String message, String path)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(),
                new ApiErrorResponse(status.value(), status.getReasonPhrase(), message, path));
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl, "http://localhost:5173", "http://127.0.0.1:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
