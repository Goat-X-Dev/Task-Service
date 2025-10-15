package com.security.maven.repository;

import com.security.maven.domain.entity.Task;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TaskRepository {

    private final Map<UUID, Task> store = new ConcurrentHashMap<>();

    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

//    public List<Task> findAll(Pageable pageable) {
//        List<Task> all = new ArrayList<>(store.values());
//        int total = all.size();
//        int start = Math.toIntExact(pageable.getOffset());
//        int end = Math.min(start + pageable.getPageSize(), total);
//        List<Task> content = start >= end ? Collections.emptyList() : all.subList(start, end);
//        return new PageImpl<>(content, pageable, total);
//    }

    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(UUID.randomUUID());
            if (task.getCreatedAt() == null) {
                task.setCreatedAt(LocalDateTime.now());
            }
        }
        task.setUpdatedAt(LocalDateTime.now());
        store.put(task.getId(), cloneTask(task));
        return task;
    }

    public boolean existsById(UUID id) {
        return store.containsKey(id);
    }

    public void deleteById(UUID id) {
        store.remove(id);
    }

    private Task cloneTask(Task t) {
        return Task.builder()
                .id(t.getId())
                .title(t.getTitle())
                .description(t.getDescription())
                .status(t.getStatus())
                .dueDate(t.getDueDate())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
