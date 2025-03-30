package backend.academy.scrapper.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcChatRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcChatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Long chatId, Boolean active) {
        String sql = "INSERT INTO chats (chat_id, active) VALUES (?, ?)";
        jdbcTemplate.update(sql, chatId, active);
    }

    public boolean exists(Long chatId) {
        String sql = "SELECT COUNT(*) FROM chats WHERE chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId);
        return count != null && count > 0;
    }

    public void delete(Long chatId) {
        String sql = "DELETE FROM chats WHERE chat_id = ?";
        jdbcTemplate.update(sql, chatId);
    }
}
