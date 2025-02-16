package backend.academy.scrapper.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ListLinksResponse {
    final private List<LinkResponse> links;
    final private int size;
}
