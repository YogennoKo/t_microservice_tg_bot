package backend.academy.models.models;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.hibernate.validator.constraints.URL;

@AllArgsConstructor
@Getter
public final class LinkUpdate {

    @NotNull
    private final Long id;

    @NotNull
    @URL
    private final String url;

    private final String description;

    @NotEmpty
    private final List<Long> tgChatIds;

    @Override
    public String toString() {
        return "Ссылка " + url + " обновлена!\n" + "Описание: " + description;
    }
}
