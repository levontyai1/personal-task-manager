package com.levon.personaltaskmanager.integration;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.dto.request.UserRequestDto;
import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.entity.User;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.util.List;

class UserControllerIT extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @AfterEach
    void tearDown() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getUsers_WhenUsersExist_ShouldReturn200AndUsersList() {
        var users = userRepository.saveAll(List.of(
                new User("Ivan", "ivan@mail.com"),
                new User("Vlad", "vlad@mail.com")
        ));

        restTestClient.get()
                .uri("/api/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$.size()").isEqualTo(users.size())
                .jsonPath("$[0].username").isEqualTo("Ivan")
                .jsonPath("$[0].email").isEqualTo("ivan@mail.com")
                .jsonPath("$[1].username").isEqualTo("Vlad")
                .jsonPath("$[1].email").isEqualTo("vlad@mail.com");
    }

    @Test
    void getUser_WhenUserExists_ShouldReturn200AndUserDto() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));

        restTestClient.get()
                .uri("/api/users/" + user.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(user.getId())
                .jsonPath("$.username").isEqualTo("Ivan")
                .jsonPath("$.email").isEqualTo("ivan@mail.com");
    }

    @Test
    void getUserById_WhenUserDoesNotExist_ShouldReturn404() {
        restTestClient.get()
                .uri("/api/users/1")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("User not found with id: 1");
    }

    @Test
    void getTasks_WhenUserExists_ShouldReturn200AndTaskDtos() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var tasks = taskRepository.saveAll(List.of(
                new Task("title1", "description1", TaskPriority.MEDIUM, user),
                new Task("title2", "description2", TaskPriority.MEDIUM, user)
        ));

        restTestClient.get()
                .uri("/api/users/" + user.getId() + "/tasks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$.size()").isEqualTo(tasks.size())
                .jsonPath("$[0].title").isEqualTo("title1")
                .jsonPath("$[0].description").isEqualTo("description1")
                .jsonPath("$[1].title").isEqualTo("title2")
                .jsonPath("$[1].description").isEqualTo("description2");
    }

    @Test
    void getTasks_WhenUserDoesNotExist_ShouldReturn404() {
        long userId = 1L;

        restTestClient.get()
                .uri("/api/users/" + userId + "/tasks")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("User not found with id: "+ userId);
    }

    @Test
    void createUser_ShouldReturn201AndUserDto() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");

        restTestClient.post()
                .uri("/api/users")
                .body(requestDto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").exists()
                .jsonPath("$.username").isEqualTo("Ivan")
                .jsonPath("$.email").isEqualTo("ivan@mail.com");
    }

    @Test
    void createUser_WhenUsernameExists_ShouldReturn409() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");
        userRepository.save(new User("Ivan", "vlad@mail.com"));

        restTestClient.post()
                .uri("/api/users")
                .body(requestDto)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT.value())
                .expectBody()
                .jsonPath("$.message").isEqualTo("Username 'Ivan' is already taken");
    }

    @Test
    void createUser_WhenEmailExists_ShouldReturn409() {
        var requestDto = new UserRequestDto("Ivan", "ivan@mail.com");
        userRepository.save(new User("Vlad", "ivan@mail.com"));

        restTestClient.post()
                .uri("/api/users")
                .body(requestDto)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT.value())
                .expectBody()
                .jsonPath("$.message").isEqualTo("Email 'ivan@mail.com' is already registered");
    }

    @Test
    void createUser_WhenDtoIsInvalid_ShouldReturn400() {
        var invalidRequest = new UserRequestDto("", "");

        restTestClient.post()
                .uri("/api/users")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request fields validation failed")
                .jsonPath("$.errors").isNotEmpty();
    }

    @Test
    void updateUser_ShouldReturn200AndUserDto() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var requestDto = new UserRequestDto("Vlad", "vlad@mail.com");

        restTestClient.put()
                .uri("/api/users/" + user.getId())
                .body(requestDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").exists()
                .jsonPath("$.username").isEqualTo("Vlad")
                .jsonPath("$.email").isEqualTo("vlad@mail.com");
    }

    @Test
    void updateUser_WhenUserDoesNotExist_ShouldReturn404() {
        var requestDto = new UserRequestDto("Vlad", "vlad@mail.com");

        restTestClient.put()
                .uri("/api/users/1")
                .body(requestDto)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("User not found with id: 1");
    }

    @Test
    void updateUser_WhenDtoIsInvalid_ShouldReturn400() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var invalidRequest = new UserRequestDto("", "");

        restTestClient.put()
                .uri("/api/users/" + user.getId())
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request fields validation failed")
                .jsonPath("$.errors").isNotEmpty();
    }

    @Test
    void deleteUser_ShouldReturn204() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));

        restTestClient.delete()
                .uri("/api/users/" + user.getId())
                .exchange()
                .expectStatus().isNoContent();
    }
}
