package backend.academy.models.models;

import lombok.Getter;

@Getter
public class ApiErrorResponse {

    final private String description;
    final private String code;

    public ApiErrorResponse(String description, String code) {
        this.description = description;
        this.code = code;
    }
}
