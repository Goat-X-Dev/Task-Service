package com.security.maven.service;

import com.security.maven.domain.Status;
import com.security.maven.domain.entity.Task;
import com.security.maven.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Read operations
    public List<Task> listAll() {
        return taskRepository.findAll();
    }

    public List<Task> list() {
        return taskRepository.findAll();
    }

    public Task getById(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    public Task create(Task input) {
        return taskRepository.save(input);
    }

    public Task update(UUID id, Task input) {
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        if (input.getId() != null && !id.equals(input.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Path id and body id must match");
        }

        existing.setTitle(input.getTitle());
        existing.setDescription(input.getDescription());
        existing.setStatus(input.getStatus());
        existing.setDueDate(input.getDueDate());
        return taskRepository.save(existing);
    }

    public Task updateStatus(UUID id, Status status) {
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        existing.setStatus(status);
        return taskRepository.save(existing);
    }

    public void delete(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        taskRepository.deleteById(id);
    }
}
