package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.dto.request.TaskCreateRequestDto;
import com.levon.personaltaskmanager.dto.request.TaskUpdateRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.entity.User;
import com.levon.personaltaskmanager.enums.TaskPriority;
import com.levon.personaltaskmanager.enums.TaskStatus;
import com.levon.personaltaskmanager.mapper.TaskMapper;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Transactional
    public List<TaskResponseDto> getTasks(TaskStatus status, TaskPriority priority) {
        Specification<Task> spec = (root, query, cb) -> cb.conjunction();

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }

        return taskRepository.findAll(spec).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional
    public TaskResponseDto getTask(long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    @Transactional
    public TaskResponseDto createTask(@NonNull TaskCreateRequestDto dto) {
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.userId()));

        Task taskEntity = taskMapper.toEntity(dto);

        taskEntity.setUser(user);

        Task savedTask = taskRepository.save(taskEntity);

        return taskMapper.toDto(savedTask);
    }

    @Transactional
    public TaskResponseDto updateTask(long id, TaskUpdateRequestDto dto) {
        return taskRepository.findById(id)
                .map(task -> taskRepository.save(
                        taskMapper.updateEntityFromDto(dto, task)
                ))
                .map(taskMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    @Transactional
    public void deleteTask(long id) {
        taskRepository.deleteById(id);
    }
}
