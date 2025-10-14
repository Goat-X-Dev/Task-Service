package com.security.maven.service;

import com.security.maven.domain.Status;
import com.security.maven.domain.entity.Task;
import com.security.maven.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Read operations
    public List<Task> listAll() {
        return taskRepository.findAll();
    }

    public Page<Task> list(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

    public Task getById(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    // Write operations
    @Transactional
    public Task create(Task input) {
        if (input.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New task id must be null");
        }
        return taskRepository.save(input);
    }

    @Transactional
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

    @Transactional
    public Task updateStatus(UUID id, Status status) {
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        existing.setStatus(status);
        return taskRepository.save(existing);
    }

    @Transactional
    public void delete(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        taskRepository.deleteById(id);
    }
}
