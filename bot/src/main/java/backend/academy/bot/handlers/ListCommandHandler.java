package backend.academy.bot.handlers;

import backend.academy.bot.models.ECommands;
import backend.academy.bot.services.BotService;
import backend.academy.models.models.ListLinksResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ListCommandHandler implements ICommandHandler {
    private final BotService botService;
    private static final Logger LOGGER = LoggerFactory.getLogger(ListCommandHandler.class);

    public ListCommandHandler(BotService botService) {
        this.botService = botService;
    }

    @Override
    public String handleCommand(Long chatId) {
        ListLinksResponse listOfTrackedLinks = botService.getTrackedLinks(chatId).block();
        if (listOfTrackedLinks == null) {
            LOGGER.info("The list of tracked links for chat {} is null.", chatId);
            return "Простите, произошла ошибка при получении списка отслеживаемых ссылок.";
        }
        if (listOfTrackedLinks.getSize() == 0) {
            LOGGER.info("The list of tracked links for chat {} is empty.", chatId);
            return "Список отслеживаемых ссылок пуст.";
        }
        LOGGER.info("The list of tracked links for chat {} is {}", chatId, listOfTrackedLinks);
        return "Список отслеживаемых ссылок: \n" + listOfTrackedLinks;
    }

    @Override
    public ECommands getCommand() {
        return ECommands.LIST;
    }
}
