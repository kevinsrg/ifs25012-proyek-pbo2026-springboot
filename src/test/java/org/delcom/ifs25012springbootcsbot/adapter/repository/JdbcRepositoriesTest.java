package org.delcom.ifs25012springbootcsbot.adapter.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class JdbcRepositoriesTest {
    private JdbcUserRepository users;
    private JdbcProductRepository products;
    private JdbcChatRepository chats;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:repository_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds);
        users = new JdbcUserRepository(ds);
        products = new JdbcProductRepository(ds);
        chats = new JdbcChatRepository(ds);
    }

    @Test
    void userRepositoryCoversInsertUpdateQueriesAndDelete() {
        User inserted = users.save(new User(null, "amy", "hash", "Amy", Role.USER, null));
        assertTrue(inserted.id() > 0);
        assertEquals(inserted, users.findById(inserted.id()).orElseThrow());
        assertEquals(inserted, users.findByUsername("amy").orElseThrow());
        assertEquals(1, users.findAll().size());
        User changed = new User(inserted.id(), "amy", "next", "Amy Two", Role.USER, "photo");
        assertEquals(changed, users.save(changed));
        assertEquals(changed, users.findById(inserted.id()).orElseThrow());
        assertTrue(users.findById(999).isEmpty());
        assertTrue(users.findByUsername("missing").isEmpty());
        users.deleteById(inserted.id());
        assertTrue(users.findAll().isEmpty());
    }

    @Test
    void productRepositoryCoversInsertUpdateExistsAndDelete() {
        Product inserted = products.save(new Product(null, "Cup", "Home", 30, 2, null, null));
        assertTrue(inserted.id() > 0);
        assertEquals(inserted, products.findById(inserted.id()).orElseThrow());
        assertTrue(products.existsByName("CUP"));
        assertFalse(products.existsByName("missing"));
        assertEquals(1, products.findAll().size());
        Product changed = new Product(inserted.id(), "Cup", "Kitchen", 40, 0, "Glass", "cup.png");
        assertEquals(changed, products.save(changed));
        assertEquals(changed, products.findById(inserted.id()).orElseThrow());
        assertTrue(products.findById(999).isEmpty());
        products.deleteById(inserted.id());
        assertTrue(products.findAll().isEmpty());
    }

    @Test
    void chatRepositoryCoversQueriesAndDeletes() {
        User user = users.save(new User(null, "chat-user", "hash", "Chat User", Role.USER, null));
        LocalDateTime created = LocalDateTime.of(2026, 12, 10, 10, 0);
        ChatMessage message = chats.save(new ChatMessage(null, user.id(), Sender.USER, "Hello", created));
        assertTrue(message.id() > 0);
        assertEquals(message, chats.findById(message.id()).orElseThrow());
        assertEquals(message, chats.findByUserId(user.id()).getFirst());
        assertEquals(message, chats.findAll().getFirst());
        assertTrue(chats.findById(999).isEmpty());
        chats.deleteById(message.id());
        assertTrue(chats.findAll().isEmpty());
        chats.save(new ChatMessage(null, user.id(), Sender.BOT, "Hi", created.plusMinutes(1)));
        chats.deleteByUserId(user.id());
        assertTrue(chats.findByUserId(user.id()).isEmpty());
    }
}
