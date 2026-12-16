package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.PasswordHasher;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) { this.users = users; }

    public List<User> list() { return users.findAll(); }

    public User get(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User u = get(id);
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Nama tidak boleh kosong");
        String hash = u.passwordHash();
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 4) throw new ValidationException("Password minimal 4 karakter");
            hash = PasswordHasher.hash(newPassword);
        }
        return users.save(u.withProfile(fullName.trim(), hash));
    }

    public User updatePhoto(int id, String path) throws DomainException {
        return users.save(get(id).withPhoto(path));
    }
}
