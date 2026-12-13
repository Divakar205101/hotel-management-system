package com.divakarhotels.security;


import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpiration;

    /**
     * Returns signing key.
     */
    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Returns all JWT claims.
     */
    private Claims extractAllClaims(String token) {

        return Jwts
                .parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Extract any claim.
     */
    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }

    /**
     * Extract username(email).
     */
    public String extractUsername(String token) {

        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract expiration date.
     */
    public Date extractExpiration(String token) {

        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Checks whether token is expired.
     */
    public boolean isTokenExpired(String token) {

        return extractExpiration(token)
                .before(new Date());
    }

    /**
 * Generate Access Token.
 */
public String generateAccessToken(UserDetails userDetails) {

    return generateAccessToken(new HashMap<>(), userDetails);
}

/**
 * Generate Access Token with custom claims.
 */
public String generateAccessToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails) {

    return buildToken(
            extraClaims,
            userDetails,
            jwtExpiration);
}

/**
 * Generate Refresh Token.
 */
public String generateRefreshToken(UserDetails userDetails) {

    return buildToken(
            new HashMap<>(),
            userDetails,
            refreshExpiration);
}

/**
 * Build JWT Token.
 */
private String buildToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails,
        long expiration) {

    return Jwts.builder()
        .setClaims(extraClaims)
        .setSubject(userDetails.getUsername())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(getSigningKey(), SignatureAlgorithm.HS512)
        .compact();
}

/**
 * Validate JWT Token.
 *
 * @param token JWT token
 * @param userDetails authenticated user
 * @return true if token is valid
 */
public boolean isTokenValid(
        String token,
        UserDetails userDetails) {

    try {
        final String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    } catch (Exception ex) {
        return false;
    }
}

/**
 * Validate JWT Token without UserDetails.
 *
 * Useful for Refresh Token validation.
 */
public boolean isTokenValid(String token) {
    try {
        return !isTokenExpired(token);
    } catch (Exception ex) {
        return false;
    }
}

}