package com.lucas.matriculas.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Bridge with Spring Security: loads the account by email so the login can
 * check the password. The role becomes the authority ROLE_STUDENT,
 * ROLE_PROFESSOR or ROLE_SECRETARY. Deactivated accounts cannot log in.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(UserService.normalizeEmail(email))
                .filter(User::isActive)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
