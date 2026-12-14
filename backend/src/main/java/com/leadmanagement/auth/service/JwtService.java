package com.leadmanagement.auth.service;

import com.leadmanagement.user.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    String generateAccessToken(User user);

    String extractEmail(String token);

    boolean isTokenValid(String token, UserDetails userDetails);

    long getAccessTokenSeconds();
}
