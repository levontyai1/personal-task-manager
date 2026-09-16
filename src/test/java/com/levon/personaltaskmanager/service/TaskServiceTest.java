package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.constant.TaskStatus;
import com.levon.personaltaskmanager.dto.request.TaskCreateRequestDto;
import com.levon.personaltaskmanager.dto.request.TaskUpdateRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.entity.User;
import com.levon.personaltaskmanager.exception.TaskNotFoundException;
import com.levon.personaltaskmanager.exception.UserNotFoundException;
import com.levon.personaltaskmanager.mapper.TaskMapper;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    public void getTask_WhenTaskExists_ShouldReturnTaskDto() {
        long taskId = 1L;
        long userId = 10L;
        var task = new Task();
        var dto = new TaskResponseDto(taskId, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, OffsetDateTime.now(), OffsetDateTime.now(), userId);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskMapper.toDto(task)).thenReturn(dto);

        TaskResponseDto result = taskService.getTask(taskId);

        assertNotNull(result);
        assertEquals(dto, result);

        verify(taskRepository).findById(taskId);
    }

    @Test
    public void getTask_WhenTaskDoesNotExist_ShouldThrowTaskNotFoundException() {
        long taskId = 1L;

        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        var exception = assertThrows(TaskNotFoundException.class, () ->
                taskService.getTask(taskId)
        );

        assertEquals("Task not found with id: " + taskId, exception.getMessage());

        verify(taskMapper, never()).toDto(any());
    }

    @Test
    public void createTask_ShouldReturnTaskDto() {
        long taskId = 1L;
        long realUserId = 10L;
        var requestDto = new TaskCreateRequestDto("title", "description", TaskPriority.MEDIUM, realUserId);
        var responseDto = new TaskResponseDto(taskId, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, OffsetDateTime.now(), OffsetDateTime.now(), realUserId);
        var realUser = new User();
        realUser.setId(realUserId);
        var task = new Task();
        task.setId(taskId);
        task.setTitle("title");
        task.setDescription("description");
        task.setPriority(TaskPriority.MEDIUM);

        when(userRepository.findById(realUserId)).thenReturn(Optional.of(realUser));
        when(taskMapper.toEntity(requestDto)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toDto(task)).thenReturn(responseDto);

        TaskResponseDto result = taskService.createTask(requestDto);

        assertNotNull(result);
        assertEquals(responseDto, result);

        verify(userRepository).findById(realUserId);
        verify(taskMapper).toEntity(requestDto);
        verify(taskMapper).toDto(task);

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());
        Task savedTask = taskCaptor.getValue();

        assertNotNull(savedTask.getUser());
        assertEquals(realUserId, savedTask.getUser().getId());
    }

    @Test
    public void createTask_WhenUserDoesNotExist_ShouldThrowUserNotFoundException() {
        long userId = 10L;
        var requestDto = new TaskCreateRequestDto("title", "description", TaskPriority.MEDIUM, userId);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var exception = assertThrows(UserNotFoundException.class, () ->
                taskService.createTask(requestDto)
        );

        assertEquals("User not found with id: " + userId, exception.getMessage());

        verify(taskRepository, never()).save(any());
        verifyNoInteractions(taskMapper);
    }

    @Test
    public void updateTask_WhenTaskExists_ShouldReturnTaskDto() {
        long taskId = 1L;
        long userId = 10L;
        var user = new User();
        user.setId(userId);
        var task1 = new Task("title1", "description1", TaskPriority.MEDIUM, user);
        task1.setId(taskId);
        var task2 = new Task("title2", "description2", TaskPriority.MEDIUM, user);
        task2.setId(taskId);
        var requestDto =
                new TaskUpdateRequestDto("title", "description", TaskStatus.TODO, TaskPriority.MEDIUM);
        var promise = new TaskResponseDto(taskId, "title2", "description2",
                TaskStatus.TODO, TaskPriority.MEDIUM, OffsetDateTime.now(), OffsetDateTime.now(), userId);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task1));
        when(taskMapper.updateEntityFromDto(requestDto, task1)).thenReturn(task2);
        when(taskRepository.save(task2)).thenReturn(task2);
        when(taskMapper.toDto(task2)).thenReturn(promise);

        TaskResponseDto result = taskService.updateTask(taskId, requestDto);

        assertNotNull(result);
        assertEquals(promise, result);

        verify(taskRepository).findById(taskId);
        verify(taskMapper).updateEntityFromDto(requestDto, task1);
        verify(taskRepository).save(task2);
        verify(taskMapper).toDto(task2);
    }

    @Test
    public void updateTask_WhenTaskDoesNotExist_ShouldThrowTaskNotFoundException() {
        long taskId = 1L;
        var emptyDto = new TaskUpdateRequestDto(null, null, null, null);

        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        var exception = assertThrows(TaskNotFoundException.class, () ->
                taskService.updateTask(taskId, emptyDto)
        );

        assertEquals("Task not found with id: " + taskId, exception.getMessage());

        verify(taskRepository, never()).save(any());
        verifyNoInteractions(taskMapper);
    }
}
