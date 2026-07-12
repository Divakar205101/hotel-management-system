package com.divakarhotels.service;

import java.util.List;
import java.util.Optional;

import org.springframework.validation.annotation.Validated;

import com.divakarhotels.domain.User;
import com.divakarhotels.dto.request.CreateUserRequest;
import com.divakarhotels.dto.response.UserResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Service contract for managing hotel management system users.
 */
@Validated
public interface UserService {

    /**
     * Creates a new user from an API request.
     *
     * @param request user creation request
     * @return created user response
     */
    UserResponse createUser(@Valid @NotNull CreateUserRequest request);

    /**
     * Creates a new user from a domain object.
     *
     * @param user user details
     * @return persisted user
     */
    User createUser(@Valid @NotNull User user);

    /**
     * Updates an existing user.
     *
     * @param userId user identifier
     * @param user updated user details
     * @return updated user
     */
    User updateUser(@NotNull Long userId, @Valid @NotNull User user);

    /**
     * Gets a user by identifier.
     *
     * @param userId user identifier
     * @return matching user
     */
    User getUserById(@NotNull Long userId);

    /**
     * Finds a user by email address.
     *
     * @param email email address
     * @return matching user, when present
     */
    Optional<User> findUserByEmail(@NotBlank @Email String email);

    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber phone number
     * @return matching user, when present
     */
    Optional<User> findUserByPhoneNumber(@NotBlank String phoneNumber);

    /**
     * Returns all users.
     *
     * @return users
     */
    List<User> getAllUsers();

    /**
     * Checks whether an email address already exists.
     *
     * @param email email address
     * @return true when the email exists
     */
    boolean existsByEmail(@NotBlank @Email String email);

    /**
     * Checks whether a phone number already exists.
     *
     * @param phoneNumber phone number
     * @return true when the phone number exists
     */
    boolean existsByPhoneNumber(@NotBlank String phoneNumber);

    /**
     * Deletes a user by identifier.
     *
     * @param userId user identifier
     */
    void deleteUserById(@NotNull Long userId);
}
