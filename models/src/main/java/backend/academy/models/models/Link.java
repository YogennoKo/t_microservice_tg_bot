package backend.academy.models.models;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Link {

    private Long id;

    private String url;

    private Instant lastChecked;

    public Link(Long id, String url, Instant lastChecked) {
        this.id = id;
        this.url = url;
        this.lastChecked = lastChecked;
    }
}
