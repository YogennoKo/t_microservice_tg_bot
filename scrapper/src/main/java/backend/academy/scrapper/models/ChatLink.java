package backend.academy.scrapper.models;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "chat_links")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ChatLinkId.class)
public class ChatLink {

    @Id
    @ManyToOne()
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;

    @Id
    @ManyToOne()
    @JoinColumn(name = "link_id", nullable = false)
    private Link link;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "chat_link_tags",
            joinColumns = {@JoinColumn(name = "chat_id"), @JoinColumn(name = "link_id")})
    @Column(name = "tag")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<String> tags;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "chat_link_filters",
            joinColumns = {@JoinColumn(name = "chat_id"), @JoinColumn(name = "link_id")})
    @Column(name = "filter")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<String> filters;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatLink chatLink = (ChatLink) o;
        return Objects.equals(chat, chatLink.chat) && Objects.equals(link, chatLink.link);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(chat, link);
    }
}
