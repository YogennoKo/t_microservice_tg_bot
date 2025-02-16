package backend.academy.bot.models;

import lombok.Getter;

@Getter
public class RemoveLinkRequest extends LinkRequest {
    public RemoveLinkRequest(String link) {
        super(link);
    }
}

