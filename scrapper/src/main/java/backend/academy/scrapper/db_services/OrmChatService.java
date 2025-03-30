package backend.academy.scrapper.db_services;

import backend.academy.scrapper.models.Chat;
import backend.academy.scrapper.repositories.OrmChatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(name = "access-type", havingValue = "ORM")
public class OrmChatService implements IChatService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrmChatService.class);
    private final OrmChatRepository ormChatRepository;

    @Autowired
    public OrmChatService(OrmChatRepository ormChatRepository) {
        this.ormChatRepository = ormChatRepository;
    }

    @Override
    @Modifying
    @Transactional
    public void addChat(Long chatId) {
        Chat chat = new Chat();
        chat.setChatId(chatId);
        chat.setActive(true);
        ormChatRepository.save(chat);
        LOGGER.info("Added chat {}", chatId);
    }

    @Override
    public boolean exists(Long chatId) {
        LOGGER.info("Checking if chat {} exists", chatId);
        return ormChatRepository.existsById(chatId);
    }

    @Override
    @Modifying
    @Transactional
    public void removeChat(Long chatId) {
        ormChatRepository.deleteById(chatId);
        LOGGER.info("Removed chat {}", chatId);
    }
}
