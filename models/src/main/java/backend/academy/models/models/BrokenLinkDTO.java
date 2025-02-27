package backend.academy.models.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;

@AllArgsConstructor
@Getter
public class BrokenLinkDTO {
    final private Long id;
    final private String url;
    final private String description;
    final private List<Long> tgChatIds;

    @Override
    public String toString() {
        return "Ссылка " + url + " невалидна!\n" +
                "Описание: " + description;
    }
}
