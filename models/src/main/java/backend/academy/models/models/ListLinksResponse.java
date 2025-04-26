package backend.academy.models.models;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public final class ListLinksResponse implements Serializable {

    private final List<LinkResponse> links;
    private final int size;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (LinkResponse link : links) {
            sb.append(link.toString()).append("\n");
        }
        return sb.toString();
    }
}
