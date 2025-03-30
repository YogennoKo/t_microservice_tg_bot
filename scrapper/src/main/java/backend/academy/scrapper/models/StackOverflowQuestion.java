package backend.academy.scrapper.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class StackOverflowQuestion {

    @JsonProperty("last_activity_date")
    private final long lastActivityDate;

    @JsonProperty("title")
    private final String title;

    @JsonProperty("owner")
    private final StackOverflowUser owner;

    @JsonProperty("creation_date")
    private final long creationDate;

    @JsonProperty("body")
    private final String body;

    public String getPreview() {
        return (body != null && body.length() > 200) ? body.substring(0, 200) + "..." : body;
    }
}
