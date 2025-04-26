package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.utility.LinkRowMapper;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLinkRepository {
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcLinkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Link> getByUrl(String url) {
        String sql = "SELECT * FROM links WHERE url = ?";
        List<Link> links = jdbcTemplate.query(sql, new LinkRowMapper(), url);
        return links.stream().findFirst();
    }

    public Link save(Link link) {
        String sql = "INSERT INTO links (url, last_checked) VALUES (?, ?) RETURNING link_id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class, link.getUrl(), Timestamp.from(link.getLastChecked()));
        link.setLinkId(id);
        return link;
    }

    public List<Link> findAll() {
        String sql = "SELECT * FROM links";
        return jdbcTemplate.query(sql, new LinkRowMapper());
    }

    public Optional<Link> findById(Long id) {
        String sql = "SELECT * FROM links WHERE link_id = ?";
        List<Link> links = jdbcTemplate.query(sql, new LinkRowMapper(), id);
        return links.stream().findFirst();
    }

    public Optional<Long> getLinkIdByUrl(String url) {
        String sql = "SELECT link_id FROM links WHERE url = ?";
        List<Long> ids = jdbcTemplate.queryForList(sql, Long.class, url);
        return ids.stream().findFirst();
    }

    public List<Link> findNextBatch(int offset, int limit) {
        String sql = "SELECT * FROM links WHERE last_checked < ? ORDER BY last_checked ASC LIMIT ? OFFSET ?";
        Instant threshold = Instant.now().minus(2, ChronoUnit.MINUTES);
        Timestamp thresholdTimestamp = Timestamp.from(threshold);
        return jdbcTemplate.query(sql, new LinkRowMapper(), thresholdTimestamp, limit, offset);
    }

    public void updateLastChecked(Long id, Instant now) {
        String sql = "UPDATE links SET last_checked = ? WHERE link_id = ?";
        jdbcTemplate.update(sql, Timestamp.from(now), id);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM links WHERE link_id = ?";
        jdbcTemplate.update(sql, id);
    }
}
