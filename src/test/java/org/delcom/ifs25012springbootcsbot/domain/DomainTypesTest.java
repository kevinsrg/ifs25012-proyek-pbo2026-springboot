package org.delcom.ifs25012springbootcsbot.domain;

import org.delcom.ifs25012springbootcsbot.domain.entity.*;
import org.delcom.ifs25012springbootcsbot.domain.exception.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainTypesTest {
    @Test
    void passwordHashingAndValueUpdatesPreserveExpectedFields() {
        String hash = PasswordHasher.hash("密碼");
        assertEquals(64, hash.length());
        assertTrue(PasswordHasher.matches("密碼", hash));
        assertFalse(PasswordHasher.matches("other", hash));
        User user = new User(1, "name", hash, "Full", Role.ADMIN, "old.png");
        assertEquals(new User(1, "name", "newhash", "New", Role.ADMIN, "old.png"),
                user.withProfile("New", "newhash"));
        assertEquals(new User(1, "name", hash, "Full", Role.ADMIN, "new.png"),
                user.withPhoto("new.png"));
        assertEquals(Sender.USER, Sender.valueOf("USER"));
        assertEquals(Sender.BOT, Sender.valueOf("BOT"));
        assertEquals("p", new Product(1, "p", "c", 1, 0, null, null).name());
        assertEquals(2, new ChatMessage(1, 2, Sender.USER, "q", java.time.LocalDateTime.now()).userId());
        assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("text", "missing-algorithm"));
    }

    @Test
    void exceptionMessagesAreUseful() {
        assertEquals("failure", new DomainException("failure").getMessage());
        assertEquals("bad input", new ValidationException("bad input").getMessage());
        assertEquals("Produk dengan ID 3 tidak ditemukan",
                new EntityNotFoundException("Produk", 3).getMessage());
    }
}
