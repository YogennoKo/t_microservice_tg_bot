package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Chat;
import backend.academy.scrapper.models.ChatLink;
import backend.academy.scrapper.models.Link;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OrmChatLinkRepository extends JpaRepository<ChatLink, Long> {
    List<ChatLink> findByChat(Chat chat);

    List<ChatLink> findByLink(Link link);

    Optional<ChatLink> findByChatAndLink(Chat chat, Link link);

    @Modifying
    @Transactional
    void deleteByChatAndLink(Chat chat, Link link);

    @Modifying
    @Transactional
    void deleteByLink(Link link);
}
