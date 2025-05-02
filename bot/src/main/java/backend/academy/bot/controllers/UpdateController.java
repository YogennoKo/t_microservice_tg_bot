package backend.academy.bot.controllers;

import backend.academy.bot.utility.services.IMessageService;
import backend.academy.models.models.LinkUpdate;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RateLimiter(name = "defaultLimiter")
public class UpdateController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UpdateController.class);
    private final IMessageService messageService;

    public UpdateController(IMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping(value = "/updates", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> receiveUpdate(@RequestBody LinkUpdate update) {
        for (Long chatId : update.getTgChatIds()) {
            LOGGER.info("Sending update to chat {}", chatId);
            messageService.sendMessage(chatId, update.toString());
        }
        return ResponseEntity.ok().build();
    }
}
