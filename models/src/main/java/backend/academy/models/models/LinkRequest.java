package backend.academy.models.models;

import lombok.Getter;

@Getter
public abstract class LinkRequest {
    private final String link;

    public LinkRequest(String link) {
        this.link = link;
    }

}
