package backend.academy.bot.services;

import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import backend.academy.models.models.TagsDTO;
import java.util.List;

public interface IService {
    String trackLink(Long chatId, AddLinkRequest request);

    String untrackLink(Long chatId, RemoveLinkRequest request);

    ListLinksResponse getTrackedLinks(Long chatId);

    void addChat(Long chatId);

    void removeChat(Long chatId);

    ListLinksResponse getLinksByTags(Long chatId, List<String> tags);

    TagsDTO getAllTags(Long chatId);
}
