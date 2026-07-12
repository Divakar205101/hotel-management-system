package com.divakarhotels.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Standard JSON error response returned by global exception handling.
 *
 * @param timestamp error timestamp
 * @param status HTTP status code
 * @param error HTTP reason phrase
 * @param message human-readable error message
 * @param path request path
 * @param fieldErrors validation errors keyed by field name
 */
@Builder
@Schema(name = "ErrorResponse", description = "Standard API error response.")
public record ErrorResponse(
        @Schema(description = "Error timestamp.", example = "2026-06-26T18:30:00")
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code.", example = "400")
        int status,

        @Schema(description = "HTTP reason phrase.", example = "Bad Request")
        String error,

        @Schema(description = "Human-readable error message.", example = "Validation failed")
        String message,

        @Schema(description = "Request path.", example = "/api/v1/users")
        String path,

        @Schema(description = "Field-level validation errors.")
        Map<String, String> fieldErrors
) {
}
