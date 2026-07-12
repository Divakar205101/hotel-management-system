package com.divakarhotels.serviceimpl;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.User;
import com.divakarhotels.dto.request.CreateUserRequest;
import com.divakarhotels.dto.response.UserResponse;
import com.divakarhotels.exceptionhandler.DuplicateEmailException;
import com.divakarhotels.exceptionhandler.DuplicatePhoneNumberException;
import com.divakarhotels.exceptionhandler.RoleNotFoundException;
import com.divakarhotels.repo.RoleRepository;
import com.divakarhotels.repo.UserRepository;
import com.divakarhotels.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Transactional implementation of user management operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a user from an API request after validating unique email, phone number, and role existence.
     *
     * @param request user creation request
     * @return created user response
     */
    @Override
    public UserResponse createUser(CreateUserRequest request) {
        Objects.requireNonNull(request, "Create user request must not be null");

        String email = normalizeEmail(request.getEmail());
        String phoneNumber = normalizeRequiredText(request.getPhoneNumber(), "Phone number");

        validateUniqueEmail(email);
        validateUniquePhoneNumber(phoneNumber);

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RoleNotFoundException(request.getRoleId()));

        User user = User.builder()
                .firstName(normalizeRequiredText(request.getFirstName(), "First name"))
                .lastName(normalizeRequiredText(request.getLastName(), "Last name"))
                .email(email)
                .phoneNumber(phoneNumber)
                .password(passwordEncoder.encode(normalizeRequiredText(request.getPassword(), "Password")))
                .enabled(Boolean.TRUE)
                .accountLocked(Boolean.FALSE)
                .role(role)
                .build();

        return mapToResponse(userRepository.save(user));
    }

    /**
     * Creates a user after validating unique email, phone number, and role existence.
     *
     * @param user user details
     * @return persisted user
     */
    @Override
    public User createUser(User user) {
        Objects.requireNonNull(user, "User must not be null");

        normalizeUser(user);
        validateUniqueEmail(user.getEmail());
        validateUniquePhoneNumber(user.getPhoneNumber());
        user.setRole(getManagedRole(user.getRole()));

        return userRepository.save(user);
    }

    /**
     * Updates mutable user fields while preserving audit and identifier state.
     *
     * @param userId user identifier
     * @param user updated user details
     * @return updated user
     */
    @Override
    public User updateUser(Long userId, User user) {
        Objects.requireNonNull(userId, "User id must not be null");
        Objects.requireNonNull(user, "User must not be null");

        User existingUser = getUserById(userId);
        normalizeUser(user);
        validateEmailAvailableForUpdate(user.getEmail(), existingUser);
        validatePhoneNumberAvailableForUpdate(user.getPhoneNumber(), existingUser);

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhoneNumber(user.getPhoneNumber());
        existingUser.setPassword(user.getPassword());
        existingUser.setEnabled(defaultIfNull(user.getEnabled(), Boolean.TRUE));
        existingUser.setAccountLocked(defaultIfNull(user.getAccountLocked(), Boolean.FALSE));
        existingUser.setRole(getManagedRole(user.getRole()));

        return userRepository.save(existingUser);
    }

    /**
     * Gets a user by identifier.
     *
     * @param userId user identifier
     * @return matching user
     */
    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        Objects.requireNonNull(userId, "User id must not be null");
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + userId));
    }

    /**
     * Finds a user by email address.
     *
     * @param email email address
     * @return matching user, when present
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email));
    }

    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber phone number
     * @return matching user, when present
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByPhoneNumber(String phoneNumber) {
        return userRepository.findByPhoneNumber(normalizeRequiredText(phoneNumber, "Phone number"));
    }

    /**
     * Returns all users.
     *
     * @return users
     */
    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Checks whether an email address already exists.
     *
     * @param email email address
     * @return true when the email exists
     */
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailIgnoreCase(normalizeEmail(email));
    }

    /**
     * Checks whether a phone number already exists.
     *
     * @param phoneNumber phone number
     * @return true when the phone number exists
     */
    @Override
    @Transactional(readOnly = true)
    public boolean existsByPhoneNumber(String phoneNumber) {
        return userRepository.existsByPhoneNumber(normalizeRequiredText(phoneNumber, "Phone number"));
    }

    /**
     * Deletes a user by identifier.
     *
     * @param userId user identifier
     */
    @Override
    public void deleteUserById(Long userId) {
        Objects.requireNonNull(userId, "User id must not be null");

        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User not found with id: " + userId);
        }

        userRepository.deleteById(userId);
    }

    private void normalizeUser(User user) {
        user.setFirstName(normalizeRequiredText(user.getFirstName(), "First name"));
        user.setLastName(normalizeRequiredText(user.getLastName(), "Last name"));
        user.setEmail(normalizeEmail(user.getEmail()));
        user.setPhoneNumber(normalizeRequiredText(user.getPhoneNumber(), "Phone number"));
        user.setPassword(normalizeRequiredText(user.getPassword(), "Password"));
        user.setEnabled(defaultIfNull(user.getEnabled(), Boolean.TRUE));
        user.setAccountLocked(defaultIfNull(user.getAccountLocked(), Boolean.FALSE));
    }

    private void validateUniqueEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
    }

    private void validateUniquePhoneNumber(String phoneNumber) {
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicatePhoneNumberException(phoneNumber);
        }
    }

    private void validateEmailAvailableForUpdate(String email, User existingUser) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(user -> !user.getId().equals(existingUser.getId()))
                .ifPresent(user -> {
                    throw new IllegalArgumentException("User already exists with email: " + email);
                });
    }

    private void validatePhoneNumberAvailableForUpdate(String phoneNumber, User existingUser) {
        userRepository.findByPhoneNumber(phoneNumber)
                .filter(user -> !user.getId().equals(existingUser.getId()))
                .ifPresent(user -> {
                    throw new IllegalArgumentException("User already exists with phone number: " + phoneNumber);
                });
    }

    private Role getManagedRole(Role role) {
        Objects.requireNonNull(role, "Role must not be null");
        Objects.requireNonNull(role.getId(), "Role id must not be null");

        return roleRepository.findById(role.getId())
                .orElseThrow(() -> new RoleNotFoundException(role.getId()));
    }

    private String normalizeEmail(String email) {
        return normalizeRequiredText(email, "Email").toLowerCase(Locale.ROOT);
    }

    private String normalizeRequiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value.trim();
    }

    private Boolean defaultIfNull(Boolean value, Boolean defaultValue) {
        return value == null ? defaultValue : value;
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .roleName(user.getRole().getRoleName())
                .enabled(user.getEnabled())
                .accountLocked(user.getAccountLocked())
                .createdBy(user.getCreatedBy())
                .createdDate(user.getCreatedDate())
                .build();
    }
}
