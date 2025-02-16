package backend.academy.scrapper.models;

import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class Link {
    private Long id;
    private String url;
    private List<String> tags;
    private List<String> filters;
    private Instant lastChecked;

    public Link(Long id, String url, List<String> tags, List<String> filters, Instant lastChecked) {
        this.id = id;
        this.url = url;
        this.tags = tags;
        this.filters = filters;
        this.lastChecked = lastChecked;
    }

    public Link(Long id, AddLinkRequest addLinkRequest, Instant lastChecked) {
        this.id = id;
        this.url = addLinkRequest.getLink();
        this.tags = addLinkRequest.getTags();
        this.filters = addLinkRequest.getFilters();
        this.lastChecked = lastChecked;
    }
}
