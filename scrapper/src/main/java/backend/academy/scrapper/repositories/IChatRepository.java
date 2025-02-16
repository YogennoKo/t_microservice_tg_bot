package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Chat;
import java.util.List;

public interface IChatRepository {
    void addChat(Long chatId);

    void removeChat(Long chatId);

    boolean chatExists(Long chatId);
}
