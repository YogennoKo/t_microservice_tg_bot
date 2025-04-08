package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Chat;
import backend.academy.scrapper.models.ChatLink;
import backend.academy.scrapper.models.Link;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrmChatLinkRepository extends JpaRepository<ChatLink, Long> {
    List<ChatLink> findByChat(Chat chat);

    List<ChatLink> findByLink(Link link);

    Optional<ChatLink> findByChatAndLink(Chat chat, Link link);

    @Modifying
    void deleteByChatAndLink(Chat chat, Link link);

    @Modifying
    void deleteByLink(Link link);

    @Query("SELECT cl FROM ChatLink cl JOIN cl.tags t "
            + "WHERE cl.chat = :chat AND t IN :tags GROUP BY cl HAVING COUNT(t) = :tagSize")
    List<ChatLink> findByChatAndTagsContainingAll(Chat chat, List<String> tags, long tagSize);
}
