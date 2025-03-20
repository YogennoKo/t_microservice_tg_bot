package backend.academy.models.models;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddLinkRequest extends LinkRequest {

    private List<String> filters;

    private List<String> tags;

    public AddLinkRequest(String link, List<String> filtersList, List<String> tagsList) {
        super(link);
        this.filters = filtersList;
        this.tags = tagsList;
    }
}
