package backend.academy.models.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public final class BrokenLinkDTO {

    private final Long id;

    private final String url;

    private final String description;

    private final List<Long> tgChatIds;

    @Override
    public String toString() {
        return "Ссылка " + url + " невалидна!\n" + "Описание: " + description;
    }
}
