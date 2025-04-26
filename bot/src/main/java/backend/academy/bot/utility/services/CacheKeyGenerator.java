package backend.academy.bot.utility.services;

import org.springframework.stereotype.Component;

@Component
public class CacheKeyGenerator {

    public String chatLinkKey(Long chatId, Long linkId) {
        return chatId + ":" + linkId;
    }

    public String chatKey(Long chatId) {
        return String.valueOf(chatId);
    }

    public String linkKey(Long linkId) {
        return String.valueOf(linkId);
    }
}
