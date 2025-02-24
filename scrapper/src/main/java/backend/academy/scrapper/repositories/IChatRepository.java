package backend.academy.scrapper.repositories;

public interface IChatRepository {
    void addChat(Long chatId);

    boolean exists(Long chatId);

    void removeChat(Long chatId);
}
