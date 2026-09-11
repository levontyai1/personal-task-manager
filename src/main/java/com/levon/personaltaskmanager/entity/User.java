package com.levon.personaltaskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@NoArgsConstructor
@RequiredArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Only Latin characters, numbers, and underscores are allowed")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 symbols")
    @NotBlank(message = "Username cannot be empty")
    private String username;

    @NonNull
    @NotBlank(message = "Email obligatory")
    @Size(max = 254)
    @Email(message = "Wrong format email")
    private String email;

    @CreationTimestamp
    @Column(updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Task> tasks = new LinkedHashSet<>();


}