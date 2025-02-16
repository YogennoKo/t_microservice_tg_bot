package backend.academy.bot.controllers;

import backend.academy.bot.models.LinkUpdate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class UpdateController {

    @PostMapping("/updates")
    public ResponseEntity<Void> receiveUpdate(@RequestBody LinkUpdate update) {

        return ResponseEntity.ok().build();
    }
}
