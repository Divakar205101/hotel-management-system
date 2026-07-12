package com.divakarhotels.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload for creating a user.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreateUserRequest", description = "Payload required to create a new user.")
public class CreateUserRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Schema(description = "User first name.", example = "Divakar", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @Schema(description = "User last name.", example = "Reddy", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Schema(description = "Unique user email address.", example = "divakar@example.com", maxLength = 150, requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @Pattern(regexp = "^[0-9+()\\-\\s]{7,20}$", message = "Phone number must be valid")
    @Schema(description = "Unique user phone number.", example = "+91 9876543210", maxLength = 20, requiredMode = Schema.RequiredMode.REQUIRED)
    private String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Schema(description = "Plain text password. It is encrypted before storage.", example = "Secure@123", minLength = 8, maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @NotNull(message = "Role id is required")
    @Schema(description = "Identifier of an existing role.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roleId;
}
