package backend.academy.models.models;

import lombok.Getter;
import lombok.Setter;

/**
 * Represents an API error response.
 */
@Getter
public class ApiErrorResponse {

    /**
     * The error description.
     */
    private final String description;

    /**
     * The error code.
     */
    private final int code;

    /**
     * Constructs an ApiErrorResponse with the specified description and code.
     *
     * @param errorDescription the error description
     * @param errorCode the error code
     */
    public ApiErrorResponse(final String errorDescription, final int errorCode) {
        this.description = errorDescription;
        this.code = errorCode;
    }

}
