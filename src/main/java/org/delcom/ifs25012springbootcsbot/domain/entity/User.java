package org.delcom.ifs25012springbootcsbot.domain.entity;

public record User(Integer id, String username, String passwordHash, String fullName, Role role, String photoPath) {
    public User withProfile(String newName, String newHash) {
        return new User(id, username, newHash, newName, role, photoPath);
    }
    public User withPhoto(String path) {
        return new User(id, username, passwordHash, fullName, role, path);
    }
}
