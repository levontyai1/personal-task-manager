package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.dto.request.UserRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.dto.response.UserResponseDto;
import com.levon.personaltaskmanager.exception.ResourceAlreadyExistsException;
import com.levon.personaltaskmanager.exception.UserNotFoundException;
import com.levon.personaltaskmanager.mapper.TaskMapper;
import com.levon.personaltaskmanager.mapper.UserMapper;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserMapper userMapper;
    private final TaskMapper taskMapper;

    @Transactional
    public List<UserResponseDto> getUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Transactional
    public UserResponseDto getUser(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTasks(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }

        return taskRepository.findByUserId(id)
                .stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional
    public UserResponseDto createUser(UserRequestDto dto) {
        ensureUniqueCredentials(dto, null);

        return userMapper.toDto(
                userRepository.save(
                        userMapper.toEntity(dto)
                ));
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        ensureUniqueCredentials(dto, id);

        return userRepository.findById(id)
                .map(user -> userRepository.save(
                        userMapper.updateEntityFromDto(dto, user)
                ))
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    private void ensureUniqueCredentials(@NonNull UserRequestDto dto, Long excludeUserId) {
        if (userRepository.existsByUsernameAndIdNot(dto.username(), excludeUserId)) {
            throw new ResourceAlreadyExistsException("Username '" + dto.username() + "' is already taken");
        }
        if (userRepository.existsByEmailAndIdNot(dto.email(), excludeUserId)) {
            throw new ResourceAlreadyExistsException("Email '" + dto.email() + "' is already registered");
        }
    }
}
