package com.divakarhotels.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.RoleName;
import com.divakarhotels.domain.User;
import com.divakarhotels.dto.request.CreateUserRequest;
import com.divakarhotels.dto.response.UserResponse;
import com.divakarhotels.exceptionhandler.DuplicateEmailException;
import com.divakarhotels.exceptionhandler.DuplicatePhoneNumberException;
import com.divakarhotels.exceptionhandler.RoleNotFoundException;
import com.divakarhotels.repo.RoleRepository;
import com.divakarhotels.repo.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createUser_success() {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("JOHN@example.com ")
                .phoneNumber("+1234567890")
                .password("secret123")
                .roleId(1L)
                .build();

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(any())).thenReturn(false);

        Role role = new Role();
        role.setId(1L);
        role.setRoleName(RoleName.CUSTOMER);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("secret123")).thenReturn("ENC_PW");

        User saved = User.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("+1234567890")
                .password("ENC_PW")
                .enabled(Boolean.TRUE)
                .accountLocked(Boolean.FALSE)
                .role(role)
                .build();
        saved.setCreatedBy("SYSTEM");
        saved.setCreatedDate(LocalDateTime.now());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        when(userRepository.save(captor.capture())).thenReturn(saved);

        UserResponse resp = userService.createUser(req);

        verify(passwordEncoder).encode("secret123");
        verify(userRepository).save(any());
        verifyNoMoreInteractions(userRepository, roleRepository, passwordEncoder);

        User captured = captor.getValue();
        assertEquals("john@example.com", captured.getEmail());
        assertEquals("ENC_PW", captured.getPassword());
        assertTrue(captured.getEnabled());
        assertFalse(captured.getAccountLocked());
        assertEquals(role, captured.getRole());

        assertEquals(10L, resp.getId());
        assertEquals("John", resp.getFirstName());
        assertEquals("Doe", resp.getLastName());
        assertEquals("john@example.com", resp.getEmail());
        assertEquals("+1234567890", resp.getPhoneNumber());
        assertEquals(RoleName.CUSTOMER, resp.getRoleName());
        assertTrue(resp.getEnabled());
        assertFalse(resp.getAccountLocked());
        assertEquals("SYSTEM", resp.getCreatedBy());
        assertNotNull(resp.getCreatedDate());
    }

    @Test
    void createUser_duplicateEmail() {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1")
                .password("passpass")
                .roleId(1L)
                .build();

        when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.createUser(req));

        verify(userRepository).existsByEmail("a@b.com");
        verifyNoMoreInteractions(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void createUser_duplicatePhone() {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1")
                .password("passpass")
                .roleId(1L)
                .build();

        when(userRepository.existsByEmail("a@b.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+1")).thenReturn(true);

        assertThrows(DuplicatePhoneNumberException.class, () -> userService.createUser(req));

        verify(userRepository).existsByEmail("a@b.com");
        verify(userRepository).existsByPhoneNumber("+1");
        verifyNoMoreInteractions(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void createUser_roleNotFound() {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1")
                .password("passpass")
                .roleId(99L)
                .build();

        when(userRepository.existsByEmail("a@b.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+1")).thenReturn(false);
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RoleNotFoundException.class, () -> userService.createUser(req));

        verify(roleRepository).findById(99L);
        verifyNoMoreInteractions(userRepository, roleRepository, passwordEncoder);
    }
}
