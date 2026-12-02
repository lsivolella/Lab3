package com.lucas.matriculas.dto.user;

import com.lucas.matriculas.enums.Role;

/** The logged-in user, used by the frontend to pick the menu and screens. */
public record UserResponse(String id, String name, String email, Role role) {
}
