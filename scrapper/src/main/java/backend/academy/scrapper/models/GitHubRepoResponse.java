package backend.academy.scrapper.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubRepoResponse {

    @JsonProperty("title")
    private final String title;

    @JsonProperty("user")
    private final GitHubUser user;

    @JsonProperty("created_at")
    private final String createdAt;

    @JsonProperty("updated_at")
    private final String updated_at;

    @JsonProperty("body")
    private final String body;

    public String getPreview() {
        return (body != null && body.length() > 200) ? body.substring(0, 200) + "..." : body;
    }
}
