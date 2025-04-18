package backend.academy.scrapper.db_services;

import backend.academy.scrapper.repositories.JdbcChatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcChatService implements IChatService {

    private final JdbcChatRepository chatRepository;

    @Autowired
    public JdbcChatService(JdbcChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void addChat(Long chatId) {
        chatRepository.save(chatId, true);
        log.info("Added chat {}", chatId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long chatId) {
        log.info("Checking if chat {} exists", chatId);
        return chatRepository.exists(chatId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void removeChat(Long chatId) {
        chatRepository.delete(chatId);
        log.info("Removed chat {}", chatId);
    }
}
