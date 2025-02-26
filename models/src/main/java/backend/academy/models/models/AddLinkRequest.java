package backend.academy.models.models;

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
}


