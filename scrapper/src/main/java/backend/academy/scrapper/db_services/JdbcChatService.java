package backend.academy.scrapper.db_services;

import backend.academy.scrapper.repositories.JdbcChatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcChatService implements IChatService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcChatService.class);
    private final JdbcChatRepository chatRepository;

    @Autowired
    public JdbcChatService(JdbcChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @Override
    @Transactional
    public void addChat(Long chatId) {
        chatRepository.save(chatId, true);
        LOGGER.info("Added chat {}", chatId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long chatId) {
        LOGGER.info("Checking if chat {} exists", chatId);
        return chatRepository.exists(chatId);
    }

    @Override
    @Transactional
    public void removeChat(Long chatId) {
        chatRepository.delete(chatId);
        LOGGER.info("Removed chat {}", chatId);
    }
}
