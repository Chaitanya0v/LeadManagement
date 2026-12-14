package com.leadmanagement.auth.service.impl;

import com.leadmanagement.auth.AuthResponse;
import com.leadmanagement.auth.JwtProperties;
import com.leadmanagement.auth.LoginRequest;
import com.leadmanagement.auth.RefreshToken;
import com.leadmanagement.auth.RefreshTokenRepository;
import com.leadmanagement.auth.RefreshTokenRequest;
import com.leadmanagement.auth.service.AuthService;
import com.leadmanagement.auth.service.JwtService;
import com.leadmanagement.common.BadRequestException;
import com.leadmanagement.common.ForbiddenException;
import com.leadmanagement.user.User;
import com.leadmanagement.user.UserResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JwtProperties jwtProperties,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(Locale.ROOT),
                        request.password()
                )
        );
        User user = (User) authentication.getPrincipal();
        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = sha256(request.refreshToken());
        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (stored.getRevokedAt() != null) {
            throw new BadRequestException("Refresh token has been revoked");
        }
        if (!stored.getExpiresAt().isAfter(now)) {
            throw new BadRequestException("Refresh token has expired");
        }

        User user = stored.getUser();
        if (!user.isActive()) {
            throw new ForbiddenException("Account is disabled");
        }

        stored.setRevokedAt(now);
        refreshTokenRepository.save(stored);

        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.revokeByTokenHash(
                sha256(rawRefreshToken),
                LocalDateTime.now(ZoneOffset.UTC)
        );
    }

    @Override
    public UserResponse currentUser(User user) {
        return UserResponse.from(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = createRefreshToken(user);
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenSeconds(),
                UserResponse.from(user)
        );
    }

    private String createRefreshToken(User user) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(sha256(rawToken));
        refreshToken.setExpiresAt(
                LocalDateTime.now(ZoneOffset.UTC).plusDays(jwtProperties.getRefreshTokenDays())
        );
        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
