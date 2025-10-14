package com.security.maven.controller;

import com.security.maven.domain.dto.StatusUpdateRequest;
import com.security.maven.domain.entity.Task;
import com.security.maven.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // List tasks with pagination support
    @GetMapping
    public ResponseEntity<Page<Task>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(taskService.list(pageable));
    }

    // Get a single task by ID
    @GetMapping("/{id}")
    public Task getById(@PathVariable UUID id) {
        return taskService.getById(id);
    }

    // Create a new task
    @PostMapping
    public ResponseEntity<Task> create(@RequestBody @Valid Task task) {
        Task saved = taskService.create(task);
        return ResponseEntity.created(URI.create("/api/tasks/" + saved.getId())).body(saved);
    }

    // Update an existing task (full update)
    @PutMapping("/{id}")
    public Task update(@PathVariable UUID id, @RequestBody @Valid Task task) {
        return taskService.update(id, task);
    }

    // Partially update status only
    @PatchMapping("/{id}/status")
    public Task updateStatus(@PathVariable UUID id, @RequestBody @Valid StatusUpdateRequest request) {
        return taskService.updateStatus(id, request.getStatus());
    }

    // Delete a task by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hello")
    public ResponseEntity<String> getHello() {
        return ResponseEntity.ok("Hello");
    }

}
