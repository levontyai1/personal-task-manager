package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.dto.request.UserRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.dto.response.UserResponseDto;
import com.levon.personaltaskmanager.mapper.TaskMapper;
import com.levon.personaltaskmanager.mapper.UserMapper;
import com.levon.personaltaskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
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
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTasks(Long id) {
        return userRepository.findById(id)
                .map(user -> user.getTasks()
                        .stream()
                        .map(taskMapper::toDto)
                        .toList())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Transactional
    public UserResponseDto createUser(UserRequestDto dto) {
        return userMapper.toDto(
                userRepository.save(
                        userMapper.toEntity(dto)
                ));
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        return userRepository.findById(id)
                .map(user -> userRepository.save(
                        userMapper.updateEntityFromDto(dto, user)
                ))
                .map(userMapper::toDto)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
