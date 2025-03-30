package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Link;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrmLinkRepository extends JpaRepository<Link, Long> {
    Link getByUrl(String url);

    @Query(
            value =
                    "SELECT * FROM links WHERE last_checked < :threshold ORDER BY last_checked ASC OFFSET :offset LIMIT :limit",
            nativeQuery = true)
    List<Link> findNextBatch(
            @Param("offset") int offset, @Param("limit") int limit, @Param("threshold") Instant threshold);
}
