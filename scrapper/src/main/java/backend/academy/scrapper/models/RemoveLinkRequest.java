package backend.academy.scrapper.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class RemoveLinkRequest {
    final private String link;
}
