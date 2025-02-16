package backend.academy.scrapper.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AddLinkRequest {
    final private String link;
    final private List<String> tags;
    final private List<String> filters;
}
