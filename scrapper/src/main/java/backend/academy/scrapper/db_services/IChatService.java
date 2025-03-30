package backend.academy.scrapper.db_services;

public interface IChatService {
    void addChat(Long chatId);

    boolean exists(Long chatId);

    void removeChat(Long chatId);
}
