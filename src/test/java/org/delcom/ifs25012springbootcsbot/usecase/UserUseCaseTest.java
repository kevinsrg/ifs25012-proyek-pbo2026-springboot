package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.PasswordHasher;
import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserUseCaseTest {
    private final IUserRepository users = mock(IUserRepository.class);
    private final UserUseCase useCase = new UserUseCase(users);
    private final User user = new User(4, "bob", PasswordHasher.hash("oldpass"), "Bob", Role.USER, null);

    @Test
    void listsGetsAndReportsMissingUsers() throws Exception {
        when(users.findAll()).thenReturn(List.of(user));
        when(users.findById(4)).thenReturn(Optional.of(user));
        assertEquals(List.of(user), useCase.list());
        assertEquals(user, useCase.get(4));
        when(users.findById(9)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.get(9));
    }

    @Test
    void updatesNamePasswordAndPhotoWithValidation() throws Exception {
        when(users.findById(4)).thenReturn(Optional.of(user));
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));
        User renamed = useCase.updateProfile(4, " Robert ", null);
        assertEquals("Robert", renamed.fullName());
        assertEquals(user.passwordHash(), renamed.passwordHash());
        assertThrows(ValidationException.class, () -> useCase.updateProfile(4, " ", null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(4, null, null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(4, "Name", "123"));
        User passwordChanged = useCase.updateProfile(4, "Name", "newpass");
        assertTrue(PasswordHasher.matches("newpass", passwordChanged.passwordHash()));
        assertEquals(user.passwordHash(), useCase.updateProfile(4, "Name", "").passwordHash());
        assertEquals("photo.png", useCase.updatePhoto(4, "photo.png").photoPath());
        verify(users, times(4)).save(any());
    }
}
