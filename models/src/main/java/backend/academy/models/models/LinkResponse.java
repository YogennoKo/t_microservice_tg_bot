package backend.academy.models.models;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public final class LinkResponse implements Serializable {

    private final Long id;

    private final String url;

    private final List<String> tags;

    private final List<String> filters;

    @Override
    public String toString() {
        return "Ссылка: " + url + "; " + "Теги: " + tags + "; " + "Фильтры: " + filters;
    }
}
