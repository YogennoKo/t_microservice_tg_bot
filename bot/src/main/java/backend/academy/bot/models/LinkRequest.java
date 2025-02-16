package backend.academy.bot.models;

public abstract class LinkRequest {
    private final String link;

    public LinkRequest(String link) {
        this.link = link;
    }

    public String getLink() {
        return link;
    }
}

