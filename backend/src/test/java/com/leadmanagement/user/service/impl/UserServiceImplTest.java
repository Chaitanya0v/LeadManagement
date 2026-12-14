package com.leadmanagement.user.service.impl;

import com.leadmanagement.auth.RefreshTokenRepository;
import com.leadmanagement.common.BadRequestException;
import com.leadmanagement.common.ConflictException;
import com.leadmanagement.user.CreateUserRequest;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import com.leadmanagement.user.UserRepository;
import com.leadmanagement.user.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordEncoder, refreshTokenRepository);
    }

    @Test
    void ownRoleChangeIsRejected() {
        User admin = user(1L, Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> userService.updateRole(1L, Role.MANAGER, admin))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("own role");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void ownDeactivationIsRejected() {
        User admin = user(1L, Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> userService.updateStatus(1L, false, admin))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("own account");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void lastActiveAdministratorCannotBeDemoted() {
        User target = user(2L, Role.ADMIN, true);
        User actor = user(1L, Role.ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));
        when(userRepository.countByRoleAndActiveTrue(Role.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> userService.updateRole(2L, Role.MANAGER, actor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("last active administrator");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deactivationRevokesRefreshTokens() {
        User target = user(2L, Role.SALES_REP, true);
        User actor = user(1L, Role.ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(target)).thenReturn(target);

        UserResponse response = userService.updateStatus(2L, false, actor);

        assertThat(response.active()).isFalse();
        verify(refreshTokenRepository).revokeAllForUser(eq(2L), any(LocalDateTime.class));
    }

    @Test
    void duplicateEmailReturnsConflict() {
        CreateUserRequest request = new CreateUserRequest(
                "Duplicate User",
                "duplicate@leadmanagement.local",
                "Password1",
                Role.SALES_REP
        );
        when(userRepository.existsByEmailIgnoreCase("duplicate@leadmanagement.local")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already in use");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void inactiveUserCannotBeAssigned() {
        User inactive = user(2L, Role.SALES_REP, false);
        when(userRepository.findById(2L)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> userService.requireActiveById(2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("inactive");
    }

    private User user(Long id, Role role, boolean active) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setFullName("Test User " + id);
        user.setEmail("user" + id + "@leadmanagement.local");
        user.setPasswordHash("hash");
        user.setRole(role);
        user.setActive(active);
        return user;
    }
}
