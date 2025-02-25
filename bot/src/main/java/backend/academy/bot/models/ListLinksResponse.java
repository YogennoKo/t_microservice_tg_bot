package backend.academy.bot.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;

@AllArgsConstructor
@Getter
public class ListLinksResponse {
    final private List<LinkResponse> links;
    final private int size;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (LinkResponse link : links) {
            sb.append(link.toString()).append("\n");
        }
        return sb.toString();
    }
}
