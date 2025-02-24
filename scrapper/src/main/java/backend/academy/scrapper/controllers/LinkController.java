package backend.academy.scrapper.controllers;

import backend.academy.scrapper.models.AddLinkRequest;
import backend.academy.scrapper.models.ApiErrorResponse;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.models.LinkResponse;
import backend.academy.scrapper.models.ListLinksResponse;
import backend.academy.scrapper.models.RemoveLinkRequest;
import backend.academy.scrapper.repositories.IChatLinkRepository;
import backend.academy.scrapper.repositories.IChatRepository;
import backend.academy.scrapper.repositories.ILinkRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
public class LinkController {
    private final IChatRepository chatRepository;
    private final ILinkRepository linkRepository;
    private final IChatLinkRepository chatLinkRepository;

    public LinkController(IChatRepository chatRepository, ILinkRepository linkRepository,
                          IChatLinkRepository chatLinkRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.chatLinkRepository = chatLinkRepository;
    }


    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getTrackedLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        if (!chatRepository.exists(chatId)) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Чат не зарегистрирован", "400"));
        }
        List<LinkResponse> links = chatLinkRepository.getTrackedLinks(chatId).stream()
            .map(linkId -> linkRepository.getLink(linkId)
                .map(link -> new LinkResponse(link.getId(), link.getUrl(), chatLinkRepository.getTags(chatId, linkId),
                    chatLinkRepository.getFilters(chatId, linkId)))
                .orElse(null))
            .filter(Objects::nonNull)
            .toList();

        return ResponseEntity.ok(new ListLinksResponse(links, links.size()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addTracking(@RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody AddLinkRequest request) {
        if (!chatRepository.exists(chatId) || request.getLink() == null) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Некорректные параметры", "400"));
        }
        Link link = linkRepository.addLink(request.getLink());
        chatLinkRepository.addTracking(chatId, link.getId(), request.getTags(), request.getFilters());
        System.out.println("Link added: " + link.getId() + " " + link.getUrl());
        return ResponseEntity.ok(new LinkResponse(link.getId(), link.getUrl(), request.getTags(), request.getFilters()));
    }

    @DeleteMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> removeTracking(@RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody RemoveLinkRequest request) {
        if (!chatRepository.exists(chatId) || request.getLink() == null) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Некорректные параметры", "400"));
        }
        Optional<Long> linkIdOpt = linkRepository.getLinkIdByUrl(request.getLink());
        if (linkIdOpt.isEmpty() || !chatLinkRepository.removeTracking(chatId, linkIdOpt.get())) {
            return ResponseEntity.status(404).body(new ApiErrorResponse("Ссылка не найдена", "404"));
        }
        return ResponseEntity.ok(new LinkResponse(linkIdOpt.get(), request.getLink(), List.of(), List.of()));
    }
}
