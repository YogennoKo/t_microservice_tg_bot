package backend.academy.scrapper.mappers;

import backend.academy.scrapper.models.Link;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class LinkRowMapper implements RowMapper<Link> {
    @Override
    public Link mapRow(ResultSet rs, int rowNum) throws SQLException {
        Link link = new Link();
        link.setLinkId(rs.getLong("link_id"));
        link.setUrl(rs.getString("url"));
        link.setLastChecked(rs.getTimestamp("last_checked").toInstant());
        return link;
    }
}
