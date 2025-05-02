package backend.academy.scrapper.services;

import backend.academy.scrapper.models.GitHubUpdateInfo;
import backend.academy.scrapper.models.StackOverflowUpdateInfo;

public interface INotifier {
    void notify(Long id, Object data, Boolean isBroken);

    void fallback(Long id, Object data, Boolean isBroken, Throwable throwable);

    default String getDescription(Object data, String updateTemplate) {
        if (data instanceof GitHubUpdateInfo info) {
            return String.format(
                    updateTemplate,
                    info.getTitle(),
                    info.getUser(),
                    info.getCreatedAt(),
                    info.getUpdated_at(),
                    info.getBody());
        } else if (data instanceof StackOverflowUpdateInfo info) {
            return String.format(
                    updateTemplate,
                    info.getTheme(),
                    info.getUser(),
                    info.getCreatedAt(),
                    info.getUpdated_at(),
                    info.getBody());
        } else {
            return "";
        }
    }
}
