package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Chat;
import backend.academy.scrapper.repositories.OrmChatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class OrmChatService implements IChatService {

    private final OrmChatRepository ormChatRepository;

    @Autowired
    public OrmChatService(OrmChatRepository ormChatRepository) {
        this.ormChatRepository = ormChatRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void addChat(Long chatId) {
        Chat chat = new Chat();
        chat.setChatId(chatId);
        chat.setActive(true);
        ormChatRepository.save(chat);
        log.info("Added chat {}", chatId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long chatId) {
        log.info("Checking if chat {} exists", chatId);
        return ormChatRepository.existsById(chatId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "chatLinks", allEntries = true)
    public void removeChat(Long chatId) {
        ormChatRepository.deleteById(chatId);
        log.info("Removed chat {}", chatId);
    }
}
