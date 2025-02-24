package backend.academy.bot.utility.services;

public interface IMessageService {
    void sendMessage(Long chatId, String text);
}
