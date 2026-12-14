package com.leadmanagement.auth.service.impl;

import com.leadmanagement.auth.JwtProperties;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceImplTest {

    private static final String SECRET = "lead-management-test-signing-secret-with-enough-length";

    @Test
    void generatedTokenContainsUserIdentityAndIsValid() {
        JwtServiceImpl jwtService = jwtService(SECRET, 15);
        User user = user();

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractEmail(token)).isEqualTo(user.getEmail());
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
        assertThat(jwtService.getAccessTokenSeconds()).isEqualTo(900);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtServiceImpl jwtService = jwtService(SECRET, -1);
        User user = user();

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isFalse();
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtServiceImpl issuer = jwtService(SECRET, 15);
        JwtServiceImpl verifier = jwtService("another-lead-management-test-signing-secret-long-enough", 15);
        User user = user();

        String token = issuer.generateAccessToken(user);

        assertThat(verifier.isTokenValid(token, user)).isFalse();
    }

    private JwtServiceImpl jwtService(String secret, long accessTokenMinutes) {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(secret);
        properties.setAccessTokenMinutes(accessTokenMinutes);
        return new JwtServiceImpl(properties);
    }

    private User user() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 7L);
        user.setFullName("JWT Test User");
        user.setEmail("jwt.test@leadmanagement.local");
        user.setPasswordHash("hash");
        user.setRole(Role.SALES_REP);
        user.setActive(true);
        return user;
    }
}
