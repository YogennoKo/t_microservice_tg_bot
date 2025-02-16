package backend.academy.bot.models;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddLinkRequest extends LinkRequest {
    private List<String> filters;
    private List<String> tags;

    public AddLinkRequest(String link, List<String> filters, List<String> tags) {
        super(link);
        this.filters = filters;
        this.tags = tags;
    }

    public List<String> getFilters() {
        return filters;
    }

    public void setFilters(List<String> filters) {
        this.filters = filters;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}

