package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Chat;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatRepository implements IChatRepository {
    private final Map<Long, Chat> chats = new ConcurrentHashMap<>();

    @Override
    public void addChat(Long chatId) {
        chats.putIfAbsent(chatId, new Chat(chatId));
    }

    @Override
    public void removeChat(Long chatId) {
        chats.remove(chatId);
    }

    @Override
    public boolean chatExists(Long chatId) {
        return chats.containsKey(chatId);
    }

    public List<Long> getChatsForLink(String url) {
        return linkToChats.getOrDefault(url, Collections.emptyList());
    }
}
