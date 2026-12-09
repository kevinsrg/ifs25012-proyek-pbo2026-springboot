package org.delcom.ifs25012springbootcsbot.adapter.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;
import org.delcom.ifs25012springbootcsbot.domain.repository.IChatRepository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcChatRepository implements IChatRepository {
    private static final RowMapper<ChatMessage> MAP = (rs, i) -> new ChatMessage(rs.getInt("id"),
            rs.getInt("user_id"), Sender.valueOf(rs.getString("sender")), rs.getString("content"),
            rs.getTimestamp("created_at").toLocalDateTime());
    private final JdbcTemplate jdbc;

    public JdbcChatRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override public ChatMessage save(ChatMessage m) {
        int id = JdbcSupport.insert(jdbc, "INSERT INTO chat_messages(user_id,sender,content,created_at) VALUES (?,?,?,?)",
                m.userId(), m.sender().name(), m.content(), Timestamp.valueOf(m.createdAt()));
        return new ChatMessage(id, m.userId(), m.sender(), m.content(), m.createdAt());
    }
    @Override public Optional<ChatMessage> findById(Integer id) {
        return jdbc.query("SELECT * FROM chat_messages WHERE id=?", MAP, id).stream().findFirst();
    }
    @Override public List<ChatMessage> findAll() { return jdbc.query("SELECT * FROM chat_messages ORDER BY id", MAP); }
    @Override public List<ChatMessage> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM chat_messages WHERE user_id=? ORDER BY id", MAP, userId);
    }
    @Override public void deleteById(Integer id) { jdbc.update("DELETE FROM chat_messages WHERE id=?", id); }
    @Override public void deleteByUserId(int userId) { jdbc.update("DELETE FROM chat_messages WHERE user_id=?", userId); }
}
