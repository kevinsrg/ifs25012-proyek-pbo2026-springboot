package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.PasswordHasher;
import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;

public class AuthUseCase {
    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) { this.users = users; }

    public User register(String username, String fullName, String password) throws DomainException {
        if (blank(username) || blank(fullName) || blank(password))
            throw new ValidationException("Semua field wajib diisi");
        if (password.length() < 4) throw new ValidationException("Password minimal 4 karakter");
        if (users.findByUsername(username.trim()).isPresent())
            throw new ValidationException("Username sudah dipakai");
        return users.save(new User(null, username.trim(), PasswordHasher.hash(password),
                fullName.trim(), Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password;
        return users.findByUsername(u)
                .filter(x -> PasswordHasher.matches(p, x.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    public void ensureRootAdmin(String username, String password) {
        if (users.findByUsername(username).isEmpty())
            users.save(new User(null, username, PasswordHasher.hash(password), "Administrator", Role.ADMIN, null));
    }

    private boolean blank(String s) { return s == null || s.isBlank(); }
}
