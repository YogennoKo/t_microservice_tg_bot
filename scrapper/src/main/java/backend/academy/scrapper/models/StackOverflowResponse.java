package backend.academy.scrapper.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class StackOverflowResponse {
    @JsonProperty("items")
    final private List<StackOverflowQuestion> questions;
}
