package com.divakarhotels.dto.response;

import java.time.LocalDateTime;

import com.divakarhotels.domain.RoleName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response payload containing safe user details.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UserResponse", description = "User details returned by the API. Password is never exposed.")
public class UserResponse {

    @Schema(description = "User identifier.", example = "1")
    private Long id;

    @Schema(description = "User first name.", example = "Divakar")
    private String firstName;

    @Schema(description = "User last name.", example = "Reddy")
    private String lastName;

    @Schema(description = "User email address.", example = "divakar@example.com")
    private String email;

    @Schema(description = "User phone number.", example = "+91 9876543210")
    private String phoneNumber;

    @Schema(description = "Assigned role name.", example = "ADMIN")
    private RoleName roleName;

    @Schema(description = "Whether the user is enabled.", example = "true")
    private Boolean enabled;

    @Schema(description = "Whether the account is locked.", example = "false")
    private Boolean accountLocked;

    @Schema(description = "Auditor that created this user.", example = "SYSTEM")
    private String createdBy;

    @Schema(description = "Timestamp when this user was created.", example = "2026-06-26T18:30:00")
    private LocalDateTime createdDate;
}
