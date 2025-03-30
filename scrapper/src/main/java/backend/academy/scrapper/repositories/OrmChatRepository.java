package backend.academy.scrapper.repositories;

import backend.academy.scrapper.models.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrmChatRepository extends JpaRepository<Chat, Long> {
}
