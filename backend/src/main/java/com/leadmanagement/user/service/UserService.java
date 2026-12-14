package com.leadmanagement.user.service;

import com.leadmanagement.user.CreateUserRequest;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import com.leadmanagement.user.UserResponse;

import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse create(CreateUserRequest request);

    UserResponse updateRole(Long id, Role role, User currentUser);

    UserResponse updateStatus(Long id, boolean active, User currentUser);

    User requireById(Long id);

    User requireActiveById(Long id);
}
