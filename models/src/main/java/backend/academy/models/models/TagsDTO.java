package backend.academy.models.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TagsDTO {

    private List<String> tags;

    @Override
    public String toString() {
        return "Теги: " + String.join(", ", tags);
    }
}
