package backend.academy.scrapper.controllers;

import backend.academy.scrapper.db_services.IChatService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/tg-chat")
@RateLimiter(name = "defaultLimiter")
public class ChatController {

    private final IChatService chatService;

    @Autowired
    public ChatController(IChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{id}")
    public ResponseEntity<?> registerChat(@PathVariable Long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Некорректный ID");
        }
        chatService.addChat(id);
        log.info("Chat registered: {}", id.toString().replaceAll("[\n\r]", ""));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable Long id) {
        if (!chatService.exists(id)) {
            throw new IllegalStateException("Чат не найден");
        }
        chatService.removeChat(id);
        log.info("Chat deleted: {}", id.toString().replaceAll("[\n\r]", ""));
        return ResponseEntity.ok().build();
    }
}
