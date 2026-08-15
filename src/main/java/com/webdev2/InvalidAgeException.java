package com.webdev2;

public class InvalidAgeException extends RuntimeException {
    public InvalidAgeException(int age) {
        super("Invalid age: " + age + ". Age must not be negative.");
    }
}
