package com.security.maven.domain.entity;

import com.security.maven.domain.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tasks")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    private LocalDateTime createdBy;
    private LocalDateTime updatedBy;

    @PreUpdate
    void onCreate() {
        createdBy = LocalDateTime.now();
        updatedBy = LocalDateTime.now();
    }

    @PrePersist
    void onUpdate() {
        updatedBy = LocalDateTime.now();
    }
}
