package backend.academy.models.models;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatLink {

    private final Long chatId;

    private final Long linkId;

    private final List<String> tags;

    private final List<String> filters;

    public ChatLink(Long chatId, Long linkId, List<String> tags, List<String> filters) {
        this.chatId = chatId;
        this.linkId = linkId;
        this.tags = tags;
        this.filters = filters;
    }
}
