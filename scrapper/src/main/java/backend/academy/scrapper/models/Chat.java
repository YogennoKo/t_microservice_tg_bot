package backend.academy.scrapper.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Chat {
    private Long chatId;

    public Chat(Long chatId) {
        this.chatId = chatId;
    }

}
