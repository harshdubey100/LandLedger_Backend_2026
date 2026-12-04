
package com.landledger.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:5173,https://land-ledger-frontend-2026.vercel.app,https://land-ledger-frontend-2026-15j2cjn6g.vercel.app}")
    private String allowedOrigins;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService) {
        return new JwtAuthenticationFilter(jwtService);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .filter(origin -> !origin.isBlank())
                        .toList()
        );

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtFilter) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public authentication endpoints
                        .requestMatchers(
                                "/",
                                "/error",
                                "/auth/login",
                                "/auth/register",
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()

                        // Public land verification
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/lands/*/verify"
                        ).permitAll()

                        // Buyer: incoming sale offers
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/lands/sales/incoming"
                        ).hasRole("BUYER")

                        // Registrar: pending applications
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/lands/applications/pending"
                        ).hasRole("REGISTRAR")

                        // Owner: submit land application
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/applications"
                        ).hasRole("OWNER")

                        // Registrar: approve/reject applications
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/applications/*/approve",
                                "/api/lands/applications/*/reject"
                        ).hasRole("REGISTRAR")

                        // Registrar: direct land registration
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands"
                        ).hasRole("REGISTRAR")

                        // Owner: initiate sale
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/sale/initiate"
                        ).hasRole("OWNER")

                        // Buyer: accept sale
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/sale/accept"
                        ).hasRole("BUYER")

                        // Registrar: complete ownership transfer
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/sale/register"
                        ).hasRole("REGISTRAR")

                        // Bank: lien operations
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/lien",
                                "/api/lands/*/lien/**"
                        ).hasRole("BANK")

                        // Owner: grant consent
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/consent"
                        ).hasRole("OWNER")

                        // Court: dispute operations
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/dispute",
                                "/api/lands/*/dispute/**"
                        ).hasRole("COURT")

                        // Revenue: mutation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/lands/*/mutation"
                        ).hasRole("REVENUE")

                        // Other land GET endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/lands/**"
                        ).authenticated()

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
