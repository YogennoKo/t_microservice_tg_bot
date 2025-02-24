package backend.academy.scrapper.controllers;

import backend.academy.scrapper.models.ApiErrorResponse;
import backend.academy.scrapper.repositories.IChatLinkRepository;
import backend.academy.scrapper.repositories.IChatRepository;
import backend.academy.scrapper.repositories.InMemoryChatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tg-chat")
public class ChatController {
    private final IChatRepository chatRepository;

    public ChatController(IChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @PostMapping("/{id}")
    public ResponseEntity<?> registerChat(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse("Некорректный ID", "400"));
        }
        chatRepository.addChat(id);
        System.out.println("Chat registered: " + id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable Long id) {
        if (!chatRepository.exists(id)) {
            return ResponseEntity.status(404).body(new ApiErrorResponse("Чат не найден", "404"));
        }
        chatRepository.removeChat(id);
        return ResponseEntity.ok().build();
    }
}
