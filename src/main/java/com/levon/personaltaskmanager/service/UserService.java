package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.dto.UserCreateRequestDto;
import com.levon.personaltaskmanager.dto.UserResponseDto;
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

    @Transactional
    public UserResponseDto createUser(UserCreateRequestDto dto) {
        return userMapper.toDto(
                userRepository.save(
                        userMapper.toEntity(dto)
                ));
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserCreateRequestDto dto) {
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
