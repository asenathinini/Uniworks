package za.ac.cput.uniworksbackend.security;

import za.ac.cput.uniworksbackend.domain.User;


public record AuthUser(Long id, User.UserRole role) {

    public boolean isStudent() {
        return role == User.UserRole.STUDENT;
    }

    public boolean isClient() {
        return role == User.UserRole.CLIENT;
    }

    public boolean isAdmin() {
        return role == User.UserRole.ADMIN;
    }
}