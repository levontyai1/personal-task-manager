package com.levon.personaltaskmanager.controller;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.constant.TaskStatus;
import com.levon.personaltaskmanager.dto.request.TaskCreateRequestDto;
import com.levon.personaltaskmanager.dto.request.TaskUpdateRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.exception.TaskNotFoundException;
import com.levon.personaltaskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getTasks_WithDefaultPagination_ShouldReturn200() throws Exception {
        var dto = new TaskResponseDto(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null);
        Page<TaskResponseDto> pageResponse = new PageImpl<>(List.of(dto));

        when(taskService.getTasks(any(), any(), any(Pageable.class))).thenReturn(pageResponse);

        mockMvc.perform(get("/api/tasks")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        verify(taskService).getTasks(any(), any(), any(Pageable.class));
    }

    @Test
    void getTasks_WithFilters_ShouldReturn200() throws Exception {
        var listDto = List.of(
                new TaskResponseDto(1L, "title1", "description1",
                        TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null),
                new TaskResponseDto(2L, "title2", "description2",
                        TaskStatus.DONE, TaskPriority.HIGH, null, null, null)
        );
        Page<TaskResponseDto> pageResponse = new PageImpl<>(listDto);

        when(taskService.getTasks(eq(TaskStatus.TODO), any(), any(Pageable.class))).thenReturn(pageResponse);

        mockMvc.perform(get("/api/tasks")
                        .param("status", "TODO")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(listDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        verify(taskService).getTasks(eq(TaskStatus.TODO), any(), any(Pageable.class));
    }

    @Test
    void getTasks_WithPaginationParams_ShouldReturn200() throws Exception {
        when(taskService.getTasks(any(), any(), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/tasks")
                        .param("page", "2")
                        .param("size", "15")
                        .param("sort", "createdAt,desc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(taskService).getTasks(any(), any(), pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();

        assertThat(capturedPageable.getPageNumber()).isEqualTo(2);
        assertThat(capturedPageable.getPageSize()).isEqualTo(15);

        Sort.Order order = capturedPageable.getSort().getOrderFor("createdAt");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getTaskById_WhenTaskExists_ShouldReturn200() throws Exception {
        long taskId = 1;
        var dto = new TaskResponseDto(taskId, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null);

        when(taskService.getTask(taskId)).thenReturn(dto);

        mockMvc.perform(get("/api/tasks/{id}", taskId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("title"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(taskService).getTask(taskId);
    }

    @Test
    void getTaskById_WhenTaskDoesNotExist_ShouldReturn404() throws Exception {
        long taskId = 1;

        when(taskService.getTask(taskId))
                .thenThrow(new TaskNotFoundException("Task not found with id: " + taskId));

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: " + taskId));

        verify(taskService).getTask(taskId);
    }

    @Test
    void createTask_ShouldReturn201() throws Exception {
        var requestDto = new TaskCreateRequestDto("title", "description", TaskPriority.MEDIUM, 10L);
        var responseDto = new TaskResponseDto(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null);

        when(taskService.createTask(any(TaskCreateRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/tasks")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("title"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(taskService).createTask(any(TaskCreateRequestDto.class));
    }

    @Test
    void createTask_WhenDtoIsInvalid_ShouldReturn400() throws Exception {
        var invalidRequest = new TaskCreateRequestDto("", "a".repeat(1001), null, null);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void updateTask_ShouldReturn200() throws Exception {
        long taskId = 1L;
        var requestDto =
                new TaskUpdateRequestDto("title", "description", TaskStatus.TODO, TaskPriority.MEDIUM);
        var promise = new TaskResponseDto(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null);

        when(taskService.updateTask(eq(taskId), any())).thenReturn(promise);

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("title"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(taskService).updateTask(taskId, requestDto);
    }

    @Test
    void updateTask_WhenTaskDoesNotExist_ShouldReturn404() throws Exception {
        long taskId = 1;
        var requestDto =
                new TaskUpdateRequestDto("title", "description", TaskStatus.TODO, TaskPriority.MEDIUM);

        when(taskService.updateTask(eq(taskId), any()))
                .thenThrow(new TaskNotFoundException("Task not found with id: " + taskId));

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: " + taskId));

        verify(taskService).updateTask(taskId, requestDto);
    }

    @Test
    void updateTask_WhenDtoIsInvalid_ShouldReturn400() throws Exception {
        var invalidRequest =
                new TaskUpdateRequestDto("", "a".repeat(1001), null, null);

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void deleteTask_ShouldReturn204() throws Exception {
        long taskId = 1L;

        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(taskId);
    }
}
