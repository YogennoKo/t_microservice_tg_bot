package backend.academy.scrapper.controllers;

import backend.academy.scrapper.models.AddLinkRequest;
import backend.academy.scrapper.models.Link;
import backend.academy.scrapper.models.LinkResponse;
import backend.academy.scrapper.models.ListLinksResponse;
import backend.academy.scrapper.models.RemoveLinkRequest;
import backend.academy.scrapper.repositories.IChatRepository;
import backend.academy.scrapper.repositories.ILinkRepository;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ScraperController {

    private final IChatRepository chatRepository;
    private final ILinkRepository linkRepository;

    public ScraperController(IChatRepository chatRepository, ILinkRepository linkRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
    }

    @PostMapping("/links")
    public ResponseEntity<LinkResponse> addLink(@RequestHeader("Tg-Chat-Id") Long chatId,
                                                @RequestBody AddLinkRequest request) {
        Link link = new Link(null, request.getLink(), request.getTags(), request.getFilters(), Instant.now());
        linkRepository.addLink(chatId, link);
        return ResponseEntity.ok(new LinkResponse(link.getId(), link.getUrl(), link.getTags(), link.getFilters()));
    }

    @DeleteMapping("/links")
    public ResponseEntity<Void> deleteLink(@RequestHeader("Tg-Chat-Id") Long chatId,
                                           @RequestBody RemoveLinkRequest request) {
        linkRepository.removeLink(chatId, request.getLink());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/links")
    public ResponseEntity<ListLinksResponse> getLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        List<Link> links = linkRepository.getLinks(chatId);
        List<LinkResponse> linkResponses = links.stream()
            .map(link -> new LinkResponse(link.getId(), link.getUrl(), link.getTags(), link.getFilters()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(new ListLinksResponse(linkResponses, linkResponses.size()));
    }

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<Void> addChat(@PathVariable Long id) {
        chatRepository.addChat(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tg-chat/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable Long id) {
        chatRepository.removeChat(id);
        return ResponseEntity.ok().build();
    }
}
