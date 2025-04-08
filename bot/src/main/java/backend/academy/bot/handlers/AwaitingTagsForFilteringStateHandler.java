package backend.academy.bot.handlers;

import backend.academy.bot.models.EDialogState;
import backend.academy.bot.services.IService;
import backend.academy.bot.utility.services.DialogStateService;
import backend.academy.models.models.ListLinksResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("AWAITING_TAGS_FOR_FILTERING")
public class AwaitingTagsForFilteringStateHandler implements IStateHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(AwaitingTagsForFilteringStateHandler.class);

    private final DialogStateService dialogStateService;
    private final IService botService;

    @Autowired
    public AwaitingTagsForFilteringStateHandler(DialogStateService dialogStateService, IService botService) {
        this.dialogStateService = dialogStateService;
        this.botService = botService;
    }

    @Override
    public String handleState(Long chatId, EDialogState state, String message) {
        if (message.isEmpty()) {
            LOGGER.info("No tags provided for filtering in chat {}", chatId);
            return "Ошибка: введите хотя бы один тег для фильтрации.";
        }

        String[] tags = message.split("\\s*,\\s*");
        ListLinksResponse listLinks = botService.getLinksByTags(chatId, List.of(tags));

        dialogStateService.clear(chatId);
        LOGGER.info("Tags {} have been added for filtering in chat {}", String.join(", ", tags), chatId);
        return listLinks.getSize() == 0
                ? "По вашим тегам ничего не найдено."
                : "Вот ссылки, которые соответствуют вашим тегам: \n" + listLinks;
    }
}
