package com.leadmanagement.auth.service;

import com.leadmanagement.auth.AuthResponse;
import com.leadmanagement.auth.LoginRequest;
import com.leadmanagement.auth.RefreshTokenRequest;
import com.leadmanagement.user.User;
import com.leadmanagement.user.UserResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout(String rawRefreshToken);

    UserResponse currentUser(User user);
}
