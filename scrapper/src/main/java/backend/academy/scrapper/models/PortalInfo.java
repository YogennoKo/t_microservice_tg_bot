package backend.academy.scrapper.models;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class PortalInfo {
    private Instant updated_at;
}
