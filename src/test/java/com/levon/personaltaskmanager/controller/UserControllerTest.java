package com.levon.personaltaskmanager.controller;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.constant.TaskStatus;
import com.levon.personaltaskmanager.dto.request.UserRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.dto.response.UserResponseDto;
import com.levon.personaltaskmanager.exception.ResourceAlreadyExistsException;
import com.levon.personaltaskmanager.exception.UserNotFoundException;
import com.levon.personaltaskmanager.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void getUsers_ShouldReturn200() throws Exception {
        when(userService.getUsers()).thenReturn(List.of());

        mockMvc.perform(get("/api/users")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.size()").value(0));

        verify(userService).getUsers();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturn200() throws Exception {
        long userId = 1;
        var dto = new UserResponseDto(userId, "Ivan", "ivan@mail.com", null);

        when(userService.getUser(userId)).thenReturn(dto);

        mockMvc.perform(get("/api/users/{id}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));

        verify(userService).getUser(userId);
    }

    @Test
    void getUserById_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        long userId = 1;

        when(userService.getUser(userId))
                .thenThrow(new UserNotFoundException("User not found with id: " + userId));

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: " + userId));

        verify(userService).getUser(userId);
    }

    @Test
    void getTasks_ShouldReturn200() throws Exception {
        long userId = 1;
        var tasks = new ArrayList<TaskResponseDto>();
        tasks.add(new TaskResponseDto(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null));
        tasks.add(new TaskResponseDto(2L, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null));

        when(userService.getTasks(userId)).thenReturn(tasks);

        mockMvc.perform(get("/api/users/{id}/tasks", userId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.size()").value(2));

        verify(userService).getTasks(userId);
    }

    @Test
    void getTasks_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        long userId = 1;

        when(userService.getTasks(userId))
                .thenThrow(new UserNotFoundException("User not found with id: " + userId));

        mockMvc.perform(get("/api/users/{id}/tasks", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: " + userId));

        verify(userService).getTasks(userId);
    }

    @Test
    void createUser_ShouldReturn201() throws Exception {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");
        var responseDto = new UserResponseDto(1L, "Ivan", "ivan@mail.com", null);

        when(userService.createUser(any(UserRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/users")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));

        verify(userService).createUser(any(UserRequestDto.class));
    }

    @Test
    void createUser_WhenUsernameExists_ShouldReturn409() throws Exception {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        when(userService.createUser(requestDto))
                .thenThrow(new ResourceAlreadyExistsException("Username 'Ivan' is already taken"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username 'Ivan' is already taken"));

        verify(userService).createUser(requestDto);
    }

    @Test
    void createUser_WhenEmailExists_ShouldReturn409() throws Exception {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        when(userService.createUser(requestDto))
                .thenThrow(new ResourceAlreadyExistsException("Email 'ivan@mail.com' is already registered"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email 'ivan@mail.com' is already registered"));

        verify(userService).createUser(requestDto);
    }

    @Test
    void createUser_WhenDtoIsInvalid_ShouldReturn400() throws Exception {
        var invalidRequest = new UserRequestDto("", "");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void updateUser_ShouldReturn200() throws Exception {
        long userId = 1L;
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");
        var promise = new UserResponseDto(userId, "Ivan", "ivan@mail.com", null);

        when(userService.updateUser(eq(userId), any())).thenReturn(promise);

        mockMvc.perform(put("/api/users/{id}", userId)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));

        verify(userService).updateUser(userId, requestDto);
    }

    @Test
    void updateUser_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        long userId = 1;
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        when(userService.updateUser(eq(userId), any()))
                .thenThrow(new UserNotFoundException("User not found with id: " + userId));

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: " + userId));

        verify(userService).updateUser(userId, requestDto);
    }

    @Test
    void updateUser_WhenDtoIsInvalid_ShouldReturn400() throws Exception {
        var invalidRequest = new UserRequestDto("", "");

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void deleteUser_ShouldReturn204() throws Exception {
        long userId = 1L;

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(userId);
    }
}
