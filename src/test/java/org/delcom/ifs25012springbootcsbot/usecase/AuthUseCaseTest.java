package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthUseCaseTest {
    private final IUserRepository users = mock(IUserRepository.class);
    private final AuthUseCase auth = new AuthUseCase(users);

    @Test
    void registersNormalizedUserAndRejectsInvalidOrDuplicateDetails() throws Exception {
        when(users.findByUsername("alice")).thenReturn(Optional.empty());
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));
        User registered = auth.register(" alice ", " Alice Smith ", "pass");
        assertEquals("alice", registered.username());
        assertEquals("Alice Smith", registered.fullName());
        assertEquals(Role.USER, registered.role());
        assertNotEquals("pass", registered.passwordHash());

        assertThrows(ValidationException.class, () -> auth.register(null, "name", "pass"));
        assertThrows(ValidationException.class, () -> auth.register("a", " ", "pass"));
        assertThrows(ValidationException.class, () -> auth.register("a", "name", null));
        assertThrows(ValidationException.class, () -> auth.register("a", "name", "123"));
        when(users.findByUsername("taken")).thenReturn(Optional.of(registered));
        assertThrows(ValidationException.class, () -> auth.register(" taken ", "name", "pass"));
    }

    @Test
    void loginHandlesNullsTrimmingAndWrongPasswords() throws Exception {
        User user = new User(1, "alice", org.delcom.ifs25012springbootcsbot.domain.PasswordHasher.hash("pass"),
                "Alice", Role.USER, null);
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        assertSame(user, auth.login(" alice ", "pass"));
        assertThrows(ValidationException.class, () -> auth.login(null, "pass"));
        assertThrows(ValidationException.class, () -> auth.login("alice", null));
        assertThrows(ValidationException.class, () -> auth.login("alice", "wrong"));
    }

    @Test
    void rootAdminIsCreatedOnlyOnce() {
        when(users.findByUsername("root")).thenReturn(Optional.empty(), Optional.of(
                new User(1, "root", "hash", "Administrator", Role.ADMIN, null)));
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));
        auth.ensureRootAdmin("root", "secret");
        auth.ensureRootAdmin("root", "secret");
        verify(users, times(1)).save(any());
    }
}
