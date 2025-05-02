package backend.academy.scrapper.controllers;

import backend.academy.models.models.AddLinkRequest;
import backend.academy.models.models.LinkResponse;
import backend.academy.models.models.ListLinksResponse;
import backend.academy.models.models.RemoveLinkRequest;
import backend.academy.models.models.TagsDTO;
import backend.academy.scrapper.db_services.IChatLinkService;
import backend.academy.scrapper.db_services.IChatService;
import backend.academy.scrapper.db_services.ILinkService;
import backend.academy.scrapper.models.Link;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@RateLimiter(name = "defaultLimiter")
public class LinkController {
    private final IChatService chatService;
    private final ILinkService linkService;
    private final IChatLinkService chatLinkService;

    @Autowired
    public LinkController(IChatService chatService, ILinkService linkService, IChatLinkService chatLinkService) {
        this.chatService = chatService;
        this.linkService = linkService;
        this.chatLinkService = chatLinkService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ListLinksResponse> getTrackedLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        if (!chatService.exists(chatId)) {
            throw new IllegalStateException("Чат не зарегистрирован");
        }

        List<LinkResponse> links = chatLinkService.getTrackedLinks(chatId).stream()
                .map(linkId -> linkService
                        .getLink(linkId)
                        .map(link -> new LinkResponse(
                                link.getLinkId(),
                                link.getUrl(),
                                chatLinkService.getTags(chatId, linkId),
                                chatLinkService.getFilters(chatId, linkId)))
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();

        return ResponseEntity.ok(new ListLinksResponse(links, links.size()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkResponse> addTracking(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody AddLinkRequest request) {
        if (!chatService.exists(chatId) || request.getLink() == null) {
            throw new IllegalArgumentException("Некорректные параметры");
        }

        linkService.getLinkIdByUrl(request.getLink()).ifPresent(linkId -> {
            if (chatLinkService.getTrackedLinks(chatId).contains(linkId)) {
                throw new IllegalStateException("Ссылка уже отслеживается");
            }
        });

        Link link = linkService.addLink(request.getLink());
        chatLinkService.addTracking(chatId, link.getLinkId(), request.getTags(), request.getFilters());

        return ResponseEntity.ok(
                new LinkResponse(link.getLinkId(), link.getUrl(), request.getTags(), request.getFilters()));
    }

    @DeleteMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkResponse> removeTracking(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody RemoveLinkRequest request) {
        if (!chatService.exists(chatId) || request.getLink() == null) {
            throw new IllegalArgumentException("Некорректные параметры");
        }

        Long linkId = linkService
                .getLinkIdByUrl(request.getLink())
                .orElseThrow(() -> new IllegalStateException("Ссылка не найдена"));

        if (!chatLinkService.removeTracking(chatId, linkId)) {
            throw new IllegalStateException("Ссылка не найдена");
        }

        return ResponseEntity.ok(new LinkResponse(linkId, request.getLink(), List.of(), List.of()));
    }

    @GetMapping(value = "/tags", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TagsDTO> getAllTags(@RequestHeader("Tg-Chat-Id") Long chatId) {
        if (!chatService.exists(chatId)) {
            throw new IllegalStateException("Чат не зарегистрирован");
        }
        TagsDTO tagsDTO = new TagsDTO(chatLinkService.getAllTags(chatId));
        return ResponseEntity.ok(tagsDTO);
    }

    @PutMapping(
            value = "/tags/links",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ListLinksResponse> getAllLinksByTags(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody List<String> tags) {
        if (!chatService.exists(chatId)) {
            throw new IllegalStateException("Чат не зарегистрирован");
        }

        List<LinkResponse> links;

        if (tags == null || tags.isEmpty()) {
            links = chatLinkService.getTrackedLinks(chatId).stream()
                    .map(linkId -> linkService
                            .getLink(linkId)
                            .map(link -> new LinkResponse(
                                    link.getLinkId(),
                                    link.getUrl(),
                                    chatLinkService.getTags(chatId, linkId),
                                    chatLinkService.getFilters(chatId, linkId)))
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .toList();
        } else {
            links = chatLinkService.getAllLinksByTags(chatId, tags).stream()
                    .map(linkId -> linkService
                            .getLink(linkId)
                            .map(link -> new LinkResponse(
                                    link.getLinkId(),
                                    link.getUrl(),
                                    chatLinkService.getTags(chatId, linkId),
                                    chatLinkService.getFilters(chatId, linkId)))
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .toList();
        }

        return ResponseEntity.ok(new ListLinksResponse(links, links.size()));
    }

    // TODO: Implement two endpoints: one for changing tags and one for changing filters
}
