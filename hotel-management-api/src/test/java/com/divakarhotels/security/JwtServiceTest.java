package com.divakarhotels.security;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

    private JwtService jwtService;

    private SecretKey key;

    @BeforeEach
    void setup() throws Exception {
        jwtService = new JwtService();

        key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        String b64 = Base64.getEncoder().encodeToString(key.getEncoded());

        setField(jwtService, "secretKey", b64);
        setField(jwtService, "jwtExpiration", 1000L * 60 * 60);
        setField(jwtService, "refreshExpiration", 1000L * 60 * 60 * 24);
    }

    private void setField(Object obj, String name, Object value) throws Exception {
        Field f = JwtService.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(obj, value);
    }

    @Test
    void generateAndValidateTokens() {
        UserDetails user = User.withUsername("u@e.com").password("x").authorities(java.util.Collections.emptyList()).build();

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);

        assertNotNull(access);
        assertNotNull(refresh);

        assertEquals("u@e.com", jwtService.extractUsername(access));
        assertTrue(jwtService.extractExpiration(access).after(new Date()));
        assertTrue(jwtService.isTokenValid(access, user));
        assertTrue(jwtService.isTokenValid(refresh));
    }

    @Test
    void expiredToken_isInvalid() throws Exception {
        setField(jwtService, "jwtExpiration", -1000L);

        UserDetails user = User.withUsername("u@e.com").password("x").authorities(java.util.Collections.emptyList()).build();

        String token = jwtService.generateAccessToken(user);

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void extractClaim_invalidToken_throws() {
        assertThrows(Exception.class, () -> jwtService.extractUsername("garbage"));
    }

    @Test
    void wrongUserToken_isInvalid() {
        UserDetails u1 = User.withUsername("a@e.com").password("x").authorities(java.util.Collections.emptyList()).build();
        UserDetails u2 = User.withUsername("b@e.com").password("x").authorities(java.util.Collections.emptyList()).build();

        String token = jwtService.generateAccessToken(u1);

        assertFalse(jwtService.isTokenValid(token, u2));
    }

    @Test
    void tokenWithClaims_containsClaims() {
        UserDetails user = User.withUsername("u@e.com").password("x").authorities(java.util.Collections.emptyList()).build();

        String token = jwtService.generateAccessToken(Map.of("role", "ADMIN"), user);

        String role = jwtService.extractClaim(token, claims -> claims.get("role", String.class));

        assertEquals("ADMIN", role);
    }
}
