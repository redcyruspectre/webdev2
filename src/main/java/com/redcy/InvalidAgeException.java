package com.redcy;

public class InvalidAgeException extends RuntimeException {
    public InvalidAgeException(int age) {
        super("Age cannot be negative: " + age);
    }
}
