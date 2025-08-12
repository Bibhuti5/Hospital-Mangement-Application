package com.example.hospital.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.security.interfaces.RSAPublicKey;

/**
 * Configures Spring Security as an OAuth2 Resource Server using JWTs.
 * For local development, set DISABLE_AUTH=true to bypass authentication.
 * When enabled, the JWT public key is sourced from JWT_JWK_SET_URI or JWT_PUBLIC_KEY (PEM).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Builds the stateless security filter chain. Exposes actuator without auth.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${DISABLE_AUTH:false}") boolean disableAuth
    ) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.sessionManagement(mgmt -> mgmt.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        if (disableAuth) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        } else {
            http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            );
            http.oauth2ResourceServer(oauth -> oauth.jwt());
        }
        return http.build();
    }

    /**
     * Configures the JWT decoder from a JWK set URI or an RSA public key PEM.
     */
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${DISABLE_AUTH:false}") boolean disableAuth,
            @Value("${JWT_JWK_SET_URI:}") String jwkSetUri,
            @Value("${JWT_PUBLIC_KEY:}") String rsaPublicKeyPem
    ) {
        if (disableAuth) {
            return token -> null; // Not used when auth is disabled
        }
        if (jwkSetUri != null && !jwkSetUri.isBlank()) {
            return NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        }
        if (rsaPublicKeyPem != null && !rsaPublicKeyPem.isBlank()) {
            RSAPublicKey publicKey = PemUtils.parseRsaPublicKey(rsaPublicKeyPem);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
        throw new IllegalStateException("Missing JWT_PUBLIC_KEY or JWT_JWK_SET_URI");
    }
}