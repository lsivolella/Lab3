package com.lucas.matriculas.service;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.user.ChangePasswordRequest;
import com.lucas.matriculas.dto.user.UserResponse;
import com.lucas.matriculas.repository.UserRepository;

/** The logged-in user and password change, for every profile. */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse getCurrentUser(String email) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Changes the password after checking the current one. */
    public void changePassword(String email, ChangePasswordRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
