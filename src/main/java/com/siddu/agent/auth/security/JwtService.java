
package com.siddu.agent.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey accessSecretKey;
    private final SecretKey refreshSecretKey;

    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtService(
            @Value("${app.jwt.access-secret}") String accessSecret,
            @Value("${app.jwt.refresh-secret}") String refreshSecret,
            @Value("${app.jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpiration) {

        this.accessSecretKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(accessSecret));

        this.refreshSecretKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(refreshSecret));

        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    // Generate access token
    public String generateAccessToken(UUID developerId) {

        Date issuedAt = new Date();
        Date expiration = new Date(
                issuedAt.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .subject(developerId.toString())
                .claim("token_type", "access")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(accessSecretKey)
                .compact();
    }

    // Generate refresh token
    public String generateRefreshToken(UUID developerId) {

        Date issuedAt = new Date();
        Date expiration = new Date(
                issuedAt.getTime() + refreshTokenExpiration);

        return Jwts.builder()
                .subject(developerId.toString())
                .claim("token_type", "refresh")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(refreshSecretKey)
                .compact();
    }

    // Validate access token
    public boolean isAccessTokenValid(String token) {
        try {
            Claims claims = extractAccessClaims(token);

            UUID.fromString(claims.getSubject());

            return "access".equals(claims.get("token_type", String.class));

        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // Validate refresh token
    public boolean isRefreshTokenValid(String token) {
        try {
            Claims claims = extractRefreshClaims(token);

            UUID.fromString(claims.getSubject());

            return "refresh".equals(claims.get("token_type", String.class));

        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // Extract developer ID from a valid access token
    public UUID extractDeveloperId(String token) {

        Claims claims = extractAccessClaims(token);

        return UUID.fromString(claims.getSubject());
    }
     //Extract developer  ID from a valid refresh token
    public UUID extractDeveloperIdFromRefreshToken(String token) {

        Claims claims = extractRefreshClaims(token);

        if (!"refresh".equals(claims.get("token_type", String.class))) {
            throw new IllegalArgumentException("Invalid token type");
        }

        return UUID.fromString(claims.getSubject());
    }

    // Extract access token claims
    private Claims extractAccessClaims(String token) {

        return Jwts.parser()
                .verifyWith(accessSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract refresh token claims
    private Claims extractRefreshClaims(String token) {

        return Jwts.parser()
                .verifyWith(refreshSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
