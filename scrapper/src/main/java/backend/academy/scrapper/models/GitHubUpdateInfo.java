package backend.academy.scrapper.models;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class GitHubUpdateInfo extends PortalInfo {

    private Instant updated_at;
    private final String title;
    private final String user;
    private final Instant createdAt;
    private final String body;
}
