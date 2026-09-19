package com.redcy.webdev2.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.redcy.webdev2.model.Task;

@Repository
public class TaskRepository {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public TaskRepository() {
        save(new Task(null, "Review Spring MVC routing", "Go over @Controller, @GetMapping, @PostMapping, and @PathVariable.", true));
        save(new Task(null, "Finish Prelim Lab Exam", "Implement the Task Tracker application with validation and custom error handling.", false));
        save(new Task(null, "Record walkthrough video", "Demo all Task Tracker features and explain the layered architecture.", false));
    }

    public synchronized List<Task> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    public synchronized Optional<Task> findById(Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    public synchronized Task save(Task task) {
        task.setId(idCounter.getAndIncrement());
        tasks.add(task);
        return task;
    }
}
