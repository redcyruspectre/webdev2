package com.redcy.webdev2.exception;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task with ID " + id + " was not found.");
    }

    public TaskNotFoundException(String message) {
        super(message);
    }
}
