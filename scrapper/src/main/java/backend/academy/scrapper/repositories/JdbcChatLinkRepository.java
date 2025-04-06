package backend.academy.scrapper.repositories;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcChatLinkRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcChatLinkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        String sql = "INSERT INTO chat_links (chat_id, link_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        jdbcTemplate.update(sql, chatId, linkId);

        saveTags(chatId, linkId, tags);
        saveFilters(chatId, linkId, filters);
    }

    private void saveTags(Long chatId, Long linkId, List<String> tags) {
        String sql = "INSERT INTO chat_link_tags (chat_id, link_id, tag) VALUES (?, ?, ?)";
        for (String tag : tags) {
            jdbcTemplate.update(sql, chatId, linkId, tag);
        }
    }

    private void saveFilters(Long chatId, Long linkId, List<String> filters) {
        String sql = "INSERT INTO chat_link_filters (chat_id, link_id, filter) VALUES (?, ?, ?)";
        for (String filter : filters) {
            jdbcTemplate.update(sql, chatId, linkId, filter);
        }
    }

    public List<Long> findByChat(Long chatId) {
        String sql = "SELECT link_id FROM chat_links WHERE chat_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("link_id"), chatId);
    }

    public List<Long> findByLink(Long linkId) {
        String sql = "SELECT chat_id FROM chat_links WHERE link_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("chat_id"), linkId);
    }

    public List<String> findTags(Long chatId, Long linkId) {
        String sql = "SELECT tag FROM chat_link_tags WHERE chat_id = ? AND link_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("tag"), chatId, linkId);
    }

    public List<String> findFilters(Long chatId, Long linkId) {
        String sql = "SELECT filter FROM chat_link_filters WHERE chat_id = ? AND link_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("filter"), chatId, linkId);
    }

    public List<String> findAllTags(Long chatId) {
        String sql = "SELECT DISTINCT tag FROM chat_link_tags WHERE chat_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("tag"), chatId);
    }

    public void deleteByLink(Long linkId) {
        jdbcTemplate.update("DELETE FROM chat_link_tags WHERE link_id = ?", linkId);
        jdbcTemplate.update("DELETE FROM chat_link_filters WHERE link_id = ?", linkId);
        jdbcTemplate.update("DELETE FROM chat_links WHERE link_id = ?", linkId);
    }

    public boolean delete(Long chatId, Long linkId) {
        jdbcTemplate.update("DELETE FROM chat_link_tags WHERE chat_id = ? AND link_id = ?", chatId, linkId);
        jdbcTemplate.update("DELETE FROM chat_link_filters WHERE chat_id = ? AND link_id = ?", chatId, linkId);
        return jdbcTemplate.update("DELETE FROM chat_links WHERE chat_id = ? AND link_id = ?", chatId, linkId) > 0;
    }
}
