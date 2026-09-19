package com.redcy.webdev2.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.redcy.webdev2.exception.TaskNotFoundException;
import com.redcy.webdev2.model.Task;
import com.redcy.webdev2.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    public Task save(Task task) {
        if (task.getTitle() != null) {
            task.setTitle(task.getTitle().trim());
        }
        if (task.getDescription() != null) {
            task.setDescription(task.getDescription().trim());
        }
        return taskRepository.save(task);
    }

    public Task toggleCompleted(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        task.setCompleted(!task.isCompleted());
        return task;
    }
}
