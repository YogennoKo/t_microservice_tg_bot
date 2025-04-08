package backend.academy.scrapper.repositories;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcChatLinkRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public JdbcChatLinkRepository(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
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

    public List<Long> findAllLinksByTags(Long chatId, List<String> tags) {
        String sql = "SELECT cl.link_id FROM chat_links cl "
                + "JOIN chat_link_tags t ON cl.chat_id = t.chat_id AND cl.link_id = t.link_id "
                + "WHERE cl.chat_id = :chatId AND t.tag IN (:tags) "
                + "GROUP BY cl.link_id HAVING COUNT(t.tag) = :tagSize";

        Map<String, Object> params = new HashMap<>();
        params.put("chatId", chatId);
        params.put("tags", tags);
        params.put("tagSize", (long) tags.size());

        return namedParameterJdbcTemplate.query(sql, params, (rs, rowNum) -> rs.getLong("link_id"));
    }
}
