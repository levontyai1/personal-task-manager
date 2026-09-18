package com.levon.personaltaskmanager.integration;

import com.levon.personaltaskmanager.constant.TaskPriority;
import com.levon.personaltaskmanager.constant.TaskStatus;
import com.levon.personaltaskmanager.dto.request.TaskCreateRequestDto;
import com.levon.personaltaskmanager.dto.request.TaskUpdateRequestDto;
import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.entity.User;
import com.levon.personaltaskmanager.repository.TaskRepository;
import com.levon.personaltaskmanager.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaskControllerIT extends BaseIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void tearDown() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getTasks_WithDefaultPagination_ShouldReturn200AndCorrectPage() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var tasks = taskRepository.saveAll(List.of(
                new Task("title1", "description1", TaskPriority.MEDIUM, user),
                new Task("title2", "description2", TaskPriority.MEDIUM, user)
        ));


        restTestClient.get()
                .uri("/api/tasks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.content[*].id").value((List<Integer> ids) ->
                    assertThat(ids).containsExactlyInAnyOrder(
                            tasks.get(0).getId().intValue(),
                            tasks.get(1).getId().intValue()
                    )
                )
                .jsonPath("$.page.totalElements").isEqualTo(2)
                .jsonPath("$.page.totalPages").isEqualTo(1);
    }

    @Test
    void getTasks_WithFilters_ShouldReturn200AndCorrectPage() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var tasks = taskRepository.saveAll(List.of(
                new Task("title1", "description1", TaskPriority.MEDIUM, user),
                new Task("title2", "description2", TaskPriority.LOW, user)
        ));

        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/tasks")
                        .queryParam("priority", "MEDIUM")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.content[0].id").isEqualTo(tasks.get(0).getId())
                .jsonPath("$.page.totalElements").isEqualTo(1)
                .jsonPath("$.page.totalPages").isEqualTo(1);
    }

    @Test
    void getTasks_WithPaginationParams_ShouldReturn200AndCorrectPage() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var tasks = taskRepository.saveAll(List.of(
                new Task("title1", "description1", TaskPriority.MEDIUM, user),
                new Task("title2", "description2", TaskPriority.LOW, user)
        ));

        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/tasks")
                        .queryParam("page", 0)
                        .queryParam("size", 1)
                        .queryParam("sort", "title,asc")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.content.size()").isEqualTo(1)
                .jsonPath("$.content[0].id").isEqualTo(tasks.get(0).getId())
                .jsonPath("$.page.totalElements").isEqualTo(2)
                .jsonPath("$.page.totalPages").isEqualTo(2);
    }

    @Test
    void getTaskById_WhenTaskExists_ShouldReturn200AndTaskDto() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var task = taskRepository.save(new Task("title", "description", TaskPriority.MEDIUM, user));

        restTestClient.get()
                .uri("/api/tasks/" + task.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(task.getId())
                .jsonPath("$.title").isEqualTo("title")
                .jsonPath("$.priority").isEqualTo("MEDIUM");
    }

    @Test
    void getTaskById_WhenTaskDoesNotExist_ShouldReturn404() {
        restTestClient.get()
                .uri("/api/tasks/1")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Task not found with id: 1");
    }

    @Test
    void createTask_ShouldReturn201AndTaskDto() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var requestDto =
                new TaskCreateRequestDto("title", "description", TaskPriority.MEDIUM, user.getId());

        restTestClient.post()
                .uri("/api/tasks")
                .body(requestDto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").exists()
                .jsonPath("$.title").isEqualTo("title")
                .jsonPath("$.priority").isEqualTo("MEDIUM");
    }

    @Test
    void createTask_WhenDtoIsInvalid_ShouldReturn400() {
        var invalidRequest = new TaskCreateRequestDto("", "a".repeat(1001), null, null);

        restTestClient.post()
                .uri("/api/tasks")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request fields validation failed")
                .jsonPath("$.errors").isNotEmpty();
    }

    @Test
    void updateTask_ShouldReturn200AndTaskDto() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var task = taskRepository.save(new Task("title1", "description1", TaskPriority.MEDIUM, user));
        var requestDto =
                new TaskUpdateRequestDto("title", "description", TaskStatus.DONE, TaskPriority.MEDIUM);

        restTestClient.put()
                .uri("/api/tasks/" + task.getId())
                .body(requestDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(task.getId())
                .jsonPath("$.status").isEqualTo("DONE");
    }

    @Test
    void updateTask_WhenTaskDoesNotExist_ShouldReturn404() {
        var requestDto =
                new TaskUpdateRequestDto("title", "description", TaskStatus.DONE, TaskPriority.MEDIUM);

        restTestClient.put()
                .uri("/api/tasks/1")
                .body(requestDto)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Task not found with id: 1");
    }

    @Test
    void updateTask_WhenDtoIsInvalid_ShouldReturn400() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var task = taskRepository.save(new Task("title1", "description1", TaskPriority.MEDIUM, user));
        var invalidRequest = new TaskCreateRequestDto("", "a".repeat(1001), null, null);

        restTestClient.put()
                .uri("/api/tasks/" + task.getId())
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request fields validation failed")
                .jsonPath("$.errors").isNotEmpty();
    }

    @Test
    void deleteTask_ShouldReturn204() {
        var user = userRepository.save(new User("Ivan", "ivan@mail.com"));
        var task = taskRepository.save(new Task("title1", "description1", TaskPriority.MEDIUM, user));

        restTestClient.delete()
                .uri("/api/tasks/" + task.getId())
                .exchange()
                .expectStatus().isNoContent();
    }
}
