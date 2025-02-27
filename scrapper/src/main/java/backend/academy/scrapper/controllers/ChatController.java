package backend.academy.scrapper.controllers;

import backend.academy.scrapper.repositories.IChatRepository;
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
        if (id <= 0) {
            throw new IllegalArgumentException("Некорректный ID");
        }
        chatRepository.addChat(id);
        System.out.println("Chat registered: " + id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable Long id) {
        if (!chatRepository.exists(id)) {
            throw new IllegalStateException("Чат не найден");
        }
        chatRepository.removeChat(id);
        return ResponseEntity.ok().build();
    }
}

