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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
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
    void getTasks_ShouldReturnPageOfTaskDtos() {
        TaskStatus status = TaskStatus.DONE;
        TaskPriority priority = TaskPriority.HIGH;
        Pageable pageable = PageRequest.of(0, 10);

        var list = List.of(new Task(), new Task());

        Page<Task> taskPage = new PageImpl<>(list, pageable, 1);

        var tasks = List.of(
                new TaskResponseDto(1L, "title", "description",
                        TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null),
                new TaskResponseDto(2L, "title", "description",
                        TaskStatus.TODO, TaskPriority.MEDIUM, null, null, null)
        );

        when(taskRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(taskPage);
        when(taskMapper.toDto(list.get(0))).thenReturn(tasks.get(0));
        when(taskMapper.toDto(list.get(1))).thenReturn(tasks.get(1));

        Page<TaskResponseDto> result = taskService.getTasks(status, priority, pageable);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals(2, result.getContent().size());

        assertEquals(tasks, result.getContent());

        verify(taskMapper, times(2)).toDto(any(Task.class));
    }

    @Test
    void getTasks_WhenNoTasksExist_ShouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> emptyTaskPage = new PageImpl<>(List.of(), pageable, 0);

        when(taskRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyTaskPage);

        Page<TaskResponseDto> result = taskService.getTasks(null, null, pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());

        verifyNoInteractions(taskMapper);
    }

    @Test
    public void getTask_WhenTaskExists_ShouldReturnTaskDto() {
        long taskId = 1L;
        long userId = 10L;
        var task = new Task();
        var dto = new TaskResponseDto(taskId, "title", "description",
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, userId);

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
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, realUserId);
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
                TaskStatus.TODO, TaskPriority.MEDIUM, null, null, userId);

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

    @Test
    void deleteTask_ShouldCallRepositoryDelete() {
        long taskId = 1L;

        taskService.deleteTask(taskId);

        verify(taskRepository, times(1)).deleteById(taskId);
    }
}
