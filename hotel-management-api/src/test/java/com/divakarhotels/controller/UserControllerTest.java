package com.divakarhotels.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.divakarhotels.dto.request.CreateUserRequest;
import com.divakarhotels.dto.response.UserResponse;
import com.divakarhotels.exceptionhandler.DuplicateEmailException;
import com.divakarhotels.exceptionhandler.DuplicatePhoneNumberException;
import com.divakarhotels.exceptionhandler.GlobalExceptionHandler;
import com.divakarhotels.exceptionhandler.RoleNotFoundException;
import com.divakarhotels.service.UserService;

import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void postCreateUser_returns201() throws Exception {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("+1234567890")
                .password("secret123")
                .roleId(1L)
                .build();

        UserResponse resp = UserResponse.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("+1234567890")
                .roleName(com.divakarhotels.domain.RoleName.CUSTOMER)
                .enabled(Boolean.TRUE)
                .accountLocked(Boolean.FALSE)
                .createdBy("SYSTEM")
                .createdDate(LocalDateTime.now())
                .build();

        when(userService.createUser(any(com.divakarhotels.dto.request.CreateUserRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void postCreateUser_validationError_returns400() throws Exception {
        // missing required fields
        String body = "{}";

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void postCreateUser_duplicateEmail_returns409() throws Exception {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1234567890")
                .password("passpass")
                .roleId(1L)
                .build();

        doThrow(new DuplicateEmailException("a@b.com")).when(userService).createUser(any(com.divakarhotels.dto.request.CreateUserRequest.class));

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void postCreateUser_duplicatePhone_returns409() throws Exception {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1234567890")
                .password("passpass")
                .roleId(1L)
                .build();

        doThrow(new DuplicatePhoneNumberException("+1")).when(userService).createUser(any(com.divakarhotels.dto.request.CreateUserRequest.class));

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void postCreateUser_roleNotFound_returns404() throws Exception {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1234567890")
                .password("passpass")
                .roleId(99L)
                .build();

        doThrow(new RoleNotFoundException(99L)).when(userService).createUser(any(com.divakarhotels.dto.request.CreateUserRequest.class));

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void postCreateUser_unexpectedError_returns500() throws Exception {
        CreateUserRequest req = CreateUserRequest.builder()
                .firstName("A")
                .lastName("B")
                .email("a@b.com")
                .phoneNumber("+1234567890")
                .password("passpass")
                .roleId(1L)
                .build();

        doThrow(new RuntimeException("boom")).when(userService).createUser(any(com.divakarhotels.dto.request.CreateUserRequest.class));

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
