package backend.academy.models.models;

import lombok.Getter;

@Getter
public class ApiErrorResponse {

    private final String description;

    private final int code;

    public ApiErrorResponse(String description, int code) {
        this.description = description;
        this.code = code;
    }
}
