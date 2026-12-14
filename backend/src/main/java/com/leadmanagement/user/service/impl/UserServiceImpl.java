package com.leadmanagement.user.service.impl;

import com.leadmanagement.auth.RefreshTokenRepository;
import com.leadmanagement.common.BadRequestException;
import com.leadmanagement.common.ConflictException;
import com.leadmanagement.common.ResourceNotFoundException;
import com.leadmanagement.user.CreateUserRequest;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import com.leadmanagement.user.UserRepository;
import com.leadmanagement.user.UserResponse;
import com.leadmanagement.user.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAllByOrderByFullNameAsc()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(requireById(id));
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email is already in use");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateRole(Long id, Role role, User currentUser) {
        User user = requireById(id);

        if (currentUser.getId().equals(id) && user.getRole() != role) {
            throw new BadRequestException("You cannot change your own role");
        }
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN) {
            assertNotLastActiveAdmin();
        }

        user.setRole(role);
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long id, boolean active, User currentUser) {
        User user = requireById(id);

        if (!active && currentUser.getId().equals(id)) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        if (!active && user.isActive() && user.getRole() == Role.ADMIN) {
            assertNotLastActiveAdmin();
        }

        boolean wasActive = user.isActive();
        user.setActive(active);
        User saved = userRepository.save(user);

        if (wasActive && !active) {
            refreshTokenRepository.revokeAllForUser(id, LocalDateTime.now(ZoneOffset.UTC));
        }

        return UserResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public User requireById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public User requireActiveById(Long id) {
        User user = requireById(id);
        if (!user.isActive()) {
            throw new BadRequestException("User is inactive");
        }
        return user;
    }

    private void assertNotLastActiveAdmin() {
        if (userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {
            throw new BadRequestException("The last active administrator cannot be demoted or deactivated");
        }
    }
}
