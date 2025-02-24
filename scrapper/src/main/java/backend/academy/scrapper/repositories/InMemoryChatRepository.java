package backend.academy.scrapper.repositories;

import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatRepository implements IChatRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(InMemoryChatRepository.class);
    private final Set<Long> chats = new HashSet<>();

    public void addChat(Long chatId) {
        LOGGER.info("Adding chat {}", chatId);
        chats.add(chatId);
    }

    public boolean exists(Long chatId) {
        LOGGER.info("Checking if chat {} exists", chatId);
        return chats.contains(chatId);
    }

    public void removeChat(Long chatId) {
        LOGGER.info("Removing chat {}", chatId);
        chats.remove(chatId);
    }
}
