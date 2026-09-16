package com.levon.personaltaskmanager.service;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.constant.TaskStatus;
import com.levon.personaltaskmanager.dto.request.UserRequestDto;
import com.levon.personaltaskmanager.dto.response.TaskResponseDto;
import com.levon.personaltaskmanager.dto.response.UserResponseDto;
import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.entity.User;
import com.levon.personaltaskmanager.exception.ResourceAlreadyExistsException;
import com.levon.personaltaskmanager.exception.UserNotFoundException;
import com.levon.personaltaskmanager.mapper.TaskMapper;
import com.levon.personaltaskmanager.mapper.UserMapper;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void getUsers_WhenNoUsersExist_ShouldReturnEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponseDto> result = userService.getUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(userMapper);
    }

    @Test
    public void getUser_WhenUserExists_ShouldReturnUserDto() {
        long userId = 1L;
        var user = new User();
        var dto = new UserResponseDto(userId, "Ivan", "ivan@mail.com", null);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(dto);

        UserResponseDto result = userService.getUser(userId);

        assertNotNull(result);
        assertEquals(dto, result);

        verify(userRepository).findById(userId);
    }

    @Test
    public void getUser_WhenUserDoesNotExist_ShouldThrowUserNotFoundException() {
        long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var exception = assertThrows(UserNotFoundException.class, () ->
                userService.getUser(userId)
        );

        assertEquals("User not found with id: " + userId, exception.getMessage());

        verify(userMapper, never()).toDto(any());
    }

    @Test
    public void getTasks_WhenUserExists_ShouldReturnTaskDtos() {
        long userId = 1L;
        var user = new User();

        var task1 = new Task("title1", "description1", TaskPriority.MEDIUM, user);
        task1.setId(10L);
        var task2 = new Task("title2", "description2", TaskPriority.LOW, user);
        task2.setId(11L);

        var expectedDto1 = new TaskResponseDto(10L, "title1", "description1",
                TaskStatus.TODO, TaskPriority.MEDIUM, OffsetDateTime.now(), OffsetDateTime.now(), userId);
        var expectedDto2 = new TaskResponseDto(11L, "title2", "description2",
                TaskStatus.TODO, TaskPriority.LOW, OffsetDateTime.now(), OffsetDateTime.now(), userId);

        when(userRepository.existsById(userId)).thenReturn(true);
        when(taskRepository.findByUserId(userId)).thenReturn(List.of(task1, task2));

        when(taskMapper.toDto(task1)).thenReturn(expectedDto1);
        when(taskMapper.toDto(task2)).thenReturn(expectedDto2);

        List<TaskResponseDto> result = userService.getTasks(userId);

        assertNotNull(result);
        assertEquals(2, result.size(), "Exactly 2 tasks must return");

        assertEquals(expectedDto1.id(), result.get(0).id());
        assertEquals(expectedDto1.title(), result.get(0).title());

        assertEquals(expectedDto2.id(), result.get(1).id());
        assertEquals(expectedDto2.title(), result.get(1).title());

        verify(userRepository).existsById(userId);
        verify(taskRepository).findByUserId(userId);
        verify(taskMapper).toDto(task1);
        verify(taskMapper).toDto(task2);
    }

    @Test
    public void getTasks_WhenUserDoesNotExist_ShouldThrowUserNotFoundException() {
        long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(false);

        var exception = assertThrows(UserNotFoundException.class, () ->
                userService.getTasks(userId)
        );

        assertEquals("User not found with id: " + userId, exception.getMessage());

        verify(userRepository).existsById(userId);
        verifyNoInteractions(taskRepository);
        verifyNoInteractions(taskMapper);
    }

    @Test
    public void createUser_ShouldReturnUserDto() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");
        var responseDto = new UserResponseDto(1L, "Ivan", "ivan@mail.com", null);
        var user = new User("Ivan", "ivan@mail.com");
        user.setId(1L);

        when(userMapper.toEntity(requestDto)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.createUser(requestDto);

        assertNotNull(result);
        assertEquals(responseDto, result);

        verify(userMapper).toEntity(requestDto);
    }

    @Test
    public void createUser_WhenUsernameExists_ShouldThrowResourceAlreadyExistsException() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        when(userRepository.existsByUsernameAndIdNot(requestDto.username(), null)).thenReturn(true);

        var exception = assertThrows(ResourceAlreadyExistsException.class, () ->
                userService.createUser(requestDto)
        );

        assertEquals("Username '" + requestDto.username() + "' is already taken", exception.getMessage());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper);
    }

    @Test
    public void createUser_WhenEmailExists_ShouldThrowResourceAlreadyExistsException() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        when(userRepository.existsByEmailAndIdNot(requestDto.email(), null)).thenReturn(true);

        var exception = assertThrows(ResourceAlreadyExistsException.class, () ->
                userService.createUser(requestDto)
        );

        assertEquals("Email '" + requestDto.email() + "' is already registered", exception.getMessage());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper);
    }

    @Test
    public void updateUser_WhenUserExists_ShouldReturnUserDto() {
        long userId = 1L;
        var user1 = new User("Ivan", "ivan@mail.com");
        user1.setId(userId);
        var user2 = new User("Vlad", "vlad@mail.com");
        user2.setId(userId);
        var requestDto = new UserRequestDto("Vlad", "vlad@mail.com");
        var promise = new UserResponseDto(userId, "Vlad", "vlad@mail.com", null);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userMapper.updateEntityFromDto(requestDto, user1)).thenReturn(user2);
        when(userRepository.save(user2)).thenReturn(user2);
        when(userMapper.toDto(user2)).thenReturn(promise);

        UserResponseDto result = userService.updateUser(userId, requestDto);

        assertNotNull(result);
        assertEquals(promise, result);

        verify(userRepository).findById(userId);
        verify(userMapper).updateEntityFromDto(requestDto, user1);
        verify(userRepository).save(user2);
        verify(userMapper).toDto(user2);
    }

    @Test
    public void updateUser_WhenUserDoesNotExist_ShouldThrowUserNotFoundException() {
        long userId = 1L;
        var emptyDto = new UserRequestDto(null, null);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var exception = assertThrows(UserNotFoundException.class, () ->
                userService.updateUser(userId, emptyDto)
        );

        assertEquals("User not found with id: " + userId, exception.getMessage());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper);
    }

    @Test
    void deleteUser_ShouldCallRepositoryDelete() {
        long userId = 1L;

        userService.deleteUser(userId);

        verify(userRepository, times(1)).deleteById(userId);
    }
}
