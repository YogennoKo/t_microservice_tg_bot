package backend.academy.models.models;

import lombok.Getter;

@Getter
public class LinkRequest {

    private final String link;

    public LinkRequest(String link) {
        this.link = link;
    }
}
