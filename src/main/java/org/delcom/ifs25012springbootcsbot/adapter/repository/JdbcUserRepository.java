package org.delcom.ifs25012springbootcsbot.adapter.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcUserRepository implements IUserRepository {
    private static final RowMapper<User> MAP = (rs, i) -> new User(rs.getInt("id"), rs.getString("username"),
            rs.getString("password_hash"), rs.getString("full_name"), Role.valueOf(rs.getString("role")),
            rs.getString("photo_path"));
    private final JdbcTemplate jdbc;

    public JdbcUserRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override public User save(User u) {
        if (u.id() == null) {
            int id = JdbcSupport.insert(jdbc, "INSERT INTO users(username,password_hash,full_name,role,photo_path) VALUES (?,?,?,?,?)",
                    u.username(), u.passwordHash(), u.fullName(), u.role().name(), u.photoPath());
            return new User(id, u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath());
        }
        jdbc.update("UPDATE users SET password_hash=?, full_name=?, photo_path=? WHERE id=?",
                u.passwordHash(), u.fullName(), u.photoPath(), u.id());
        return u;
    }
    @Override public Optional<User> findById(Integer id) {
        return jdbc.query("SELECT * FROM users WHERE id=?", MAP, id).stream().findFirst();
    }
    @Override public Optional<User> findByUsername(String username) {
        return jdbc.query("SELECT * FROM users WHERE username=?", MAP, username).stream().findFirst();
    }
    @Override public List<User> findAll() { return jdbc.query("SELECT * FROM users ORDER BY id", MAP); }
    @Override public void deleteById(Integer id) { jdbc.update("DELETE FROM users WHERE id=?", id); }
}
