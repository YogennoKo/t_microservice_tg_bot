package backend.academy.scrapper.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LinkResponse {
    final private Long id;
    final private String url;
    final private List<String> tags;
    final private List<String> filters;
}
