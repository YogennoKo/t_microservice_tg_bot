package backend.academy.scrapper.models;

import java.io.Serializable;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ChatLinkId implements Serializable {
    private Long chat;
    private Long link;

    @Override
    public int hashCode() {
        return Objects.hash(chat, link);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ChatLinkId that)) return false;
        return Objects.equals(chat, that.chat) && Objects.equals(link, that.link);
    }
}
